# HBase 2.6.7（部署手册 §2 定版 2.6.x，用户确认 2.6.7）
# 镜像源无社区 2.6.x tag，改为本地固定版本构建：
# 基础镜像 eclipse-temurin:17.0.15_6-jre（已验证存在）；
# 二进制 tar 包在宿主机预下载（mirrors.aliyun.com/apache/hbase/2.6.7），构建期零外网依赖。
FROM eclipse-temurin:17.0.15_6-jre

ENV HBASE_VERSION=2.6.7 \
    HBASE_HOME=/opt/hbase

COPY hbase-2.6.7-bin.tar.gz /tmp/hbase.tar.gz

RUN mkdir -p "${HBASE_HOME}" \
 && tar -xzf /tmp/hbase.tar.gz -C "${HBASE_HOME}" --strip-components=1 \
 && rm -f /tmp/hbase.tar.gz

ENV PATH="${HBASE_HOME}/bin:${PATH}"

EXPOSE 16000 16010 16020 16030

# host 网络下容器与宿主机共用网络栈，RS 监听在宿主机 IP/127.0.0.1 上，
# 因此健康检查用 127.0.0.1（用 $(hostname) 会解析到容器随机 ID，永远 refused）。
HEALTHCHECK --interval=30s --timeout=15s --retries=10 \
  CMD timeout 5 bash -c 'exec 3<>/dev/tcp/127.0.0.1/16020' || exit 1

# 伪分布式模式：连外部共享 ZK（compose 注入 HBASE_MANAGES_ZK=false 与 hbase-site.xml），
# master/regionserver 通过 hbase.master.hostname / hbase.regionserver.hostname 通告为宿主机 IP。
CMD ["bash", "-lc", "${HBASE_HOME}/bin/start-hbase.sh && exec tail -F ${HBASE_HOME}/logs/*.log"]
