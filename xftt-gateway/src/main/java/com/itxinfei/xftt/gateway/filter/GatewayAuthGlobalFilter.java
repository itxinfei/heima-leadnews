package com.itxinfei.xftt.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.CompressionCodecs;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.apache.commons.codec.digest.DigestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * BE-F10 网关统一鉴权过滤器。
 *
 * <p>职责：
 * <ul>
 *   <li><b>token 解析（统一）</b>：解析请求头 {@code token}，校验签名/有效期，
 *       把可信身份注入下游请求头 {@code X-User-Id / X-User-Name / X-User-Role}；
 *       同时无条件清除客户端伪造的同名入站头，防止越权伪造。</li>
 *   <li><b>sign 校验（可选启用）</b>：仅当请求携带 {@code md} 头时按
 *       {@code t + query 参数} 复算签名（算法与各服务 CheckSignFilter 保持一致）；
 *       未携带 md 的请求直接放行——现网三端前端尚未接入签名端，避免误伤。</li>
 * </ul>
 *
 * <p>说明：无 token 或 token 无效时<b>不拦截</b>，由下游各服务的 TokenFilter 决定
 * 是否强制登录（APP 仅生产强制，WM/ADMIN 除 /login 外强制），保持既有行为不变。
 */
@Component
public class GatewayAuthGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(GatewayAuthGlobalFilter.class);

    /** 与 xftt-utils AppJwtUtil 完全一致的密钥与算法（HS256） */
    private static final String TOKEN_ENCRY_KEY = "MDk4ZjZiY2Q0NjIxZDM3M2NhZGU0ZTgzMjYyN2I0ZjY";
    /** 签名有效窗口，与各服务 CheckSignFilter 一致 */
    private static final long SIGN_TIMEOUT = 2 * 60 * 1000L;

    private static final String HEADER_TOKEN = "token";
    private static final String HEADER_SIGN = "md";
    private static final String HEADER_TIME = "t";
    private static final String HEADER_REFRESH = "REFRESH_TOKEN";
    private static final String HEADER_USER_ID = "X-User-Id";
    private static final String HEADER_USER_NAME = "X-User-Name";
    private static final String HEADER_USER_ROLE = "X-User-Role";

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String uri = request.getPath().value();

        // 1) sign 可选校验（携带 md 头才生效，兼容未接签名端的现网调用）
        String md = request.getHeaders().getFirst(HEADER_SIGN);
        if (md != null && !md.isEmpty() && !checkSign(request)) {
            return writeError(exchange.getResponse(), 100, "无效的SIGN");
        }

        // 2) 无条件清除伪造身份头
        ServerHttpRequest cleared = request.mutate()
                .headers(h -> {
                    h.remove(HEADER_USER_ID);
                    h.remove(HEADER_USER_NAME);
                    h.remove(HEADER_USER_ROLE);
                })
                .build();

        // 3) token 解析（统一）：有效则注入可信身份；无效/过期仅不注入，交下游处理
        String token = request.getHeaders().getFirst(HEADER_TOKEN);
        Claims claims = parseToken(token);
        if (claims == null) {
            return chain.filter(exchange.mutate().request(cleared).build());
        }
        int state = verifyToken(claims);
        if (state == 1 || state == 2) {
            if (log.isDebugEnabled()) {
                log.debug("gateway token invalid, state={}, uri={}", state, uri);
            }
            return chain.filter(exchange.mutate().request(cleared).build());
        }

        Object id = claims.get("id");
        Object name = claims.get("name");
        ServerHttpRequest authenticated = cleared.mutate()
                .header(HEADER_USER_ID, id == null ? "" : String.valueOf(id))
                .header(HEADER_USER_ROLE, resolveRole(uri))
                .build();
        if (name != null) {
            authenticated = authenticated.mutate().header(HEADER_USER_NAME, String.valueOf(name)).build();
        }

        ServerWebExchange next = exchange.mutate().request(authenticated).build();
        // 临近过期：下发刷新 token（与 Wm/Admin TokenFilter 行为一致）
        if (state == 0) {
            String refreshed = rebuildToken(claims);
            if (refreshed != null) {
                exchange.getResponse().getHeaders().add(HEADER_REFRESH, refreshed);
            }
        }
        // 联调观测：响应回显网关解析出的用户 id
        exchange.getResponse().getHeaders().add("X-Gateway-User-Id", id == null ? "" : String.valueOf(id));
        return chain.filter(next);
    }

    /**
     * 复刻各服务 CheckSignFilter 的验签逻辑：query 参数 + t（header）参与排序拼接，MD5 大写。
     */
    private boolean checkSign(ServerHttpRequest request) {
        String timeHeader = request.getHeaders().getFirst(HEADER_TIME);
        if (timeHeader == null || timeHeader.isEmpty()) {
            return false;
        }
        long t;
        try {
            t = Long.parseLong(timeHeader);
        } catch (NumberFormatException e) {
            return false;
        }
        long diff = System.currentTimeMillis() - t;
        if (diff <= 0 || diff >= SIGN_TIMEOUT) {
            return false;
        }
        SortedMap<String, String> params = new TreeMap<>();
        String queryString = request.getURI().getRawQuery();
        if (queryString != null && !queryString.isEmpty()) {
            for (String pair : URLDecoder.decode(queryString, StandardCharsets.UTF_8).split("&")) {
                int idx = pair.indexOf('=');
                if (idx > 0) {
                    params.put(pair.substring(0, idx), pair.substring(idx + 1));
                }
            }
        }
        params.put(HEADER_TIME, timeHeader);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (!"sign".equals(entry.getKey())
                    && entry.getKey() != null && !entry.getKey().isEmpty()
                    && entry.getValue() != null && !entry.getValue().isEmpty()) {
                sb.append(entry.getKey()).append('=').append(entry.getValue());
            }
        }
        String expected = DigestUtils.md5Hex(sb.toString()).toUpperCase();
        return expected.equalsIgnoreCase(request.getHeaders().getFirst(HEADER_SIGN));
    }

    private Claims parseToken(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        try {
            Jws<Claims> jws = Jwts.parser().verifyWith(generalKey()).build().parseSignedClaims(token);
            return jws.getPayload();
        } catch (ExpiredJwtException e) {
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * @return -1：有效且无需刷新；0：有效但需刷新；1：过期；2：异常
     */
    private int verifyToken(Claims claims) {
        if (claims == null) {
            return 1;
        }
        try {
            Date expiration = claims.getExpiration();
            if (expiration == null || expiration.before(new Date())) {
                return 1;
            }
            return (expiration.getTime() - System.currentTimeMillis()) > 300_000L ? -1 : 0;
        } catch (Exception e) {
            return 2;
        }
    }

    /**
     * 用原 claims 重新签发 token（保持与 AppJwtUtil 相同的 payload 语义）。
     */
    private String rebuildToken(Claims claims) {
        try {
            return Jwts.builder()
                    .subject("system")
                    .issuer("xftt")
                    .audience().add("app").and()
                    .compressWith(CompressionCodecs.GZIP)
                    .signWith(generalKey(), Jwts.SIG.HS256)
                    .expiration(new Date(System.currentTimeMillis() + 3_600_000L))
                    .claims(Map.of("id", Objects.requireNonNull(claims.get("id"))))
                    .compact();
        } catch (Exception e) {
            log.warn("gateway rebuild token failed", e);
            return null;
        }
    }

    private String resolveRole(String uri) {
        if (uri.startsWith("/xftt-admin")) {
            return "admin";
        }
        if (uri.startsWith("/xftt-media")) {
            return "wm";
        }
        return "app";
    }

    private SecretKey generalKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(TOKEN_ENCRY_KEY));
    }

    private Mono<Void> writeError(ServerHttpResponse response, int code, String message) {
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body;
        try {
            body = objectMapper.writeValueAsBytes(
                    Map.of("code", code, "data", "", "error_message", message));
        } catch (Exception e) {
            body = ("{\"code\":" + code + ",\"error_message\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
        }
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body)));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
