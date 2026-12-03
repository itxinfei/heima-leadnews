package com.itxinfei.xftt.common.jackson;

import com.itxinfei.xftt.utils.common.IdsUtils;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ValueDeserializer;

/**
 * 用于反序列化自增数字的混淆解密
 */
public class ConfusionDeserializer extends ValueDeserializer<Object> {

    ValueDeserializer<Object> deserializer = null;
    JavaType type = null;

    public ConfusionDeserializer(ValueDeserializer<Object> deserializer, JavaType type) {
        this.deserializer = deserializer;
        this.type = type;
    }

    @Override
    public Object deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
        String text = p.getValueAsString();
        if (isInteger()) {
            // 优先按密文解密，失败时回退明文数字（Jackson 3 中 updateBuilder 阶段属性 deserializer 均为 null，不能依赖委托）
            try {
                return IdsUtils.decryptInt(text);
            } catch (Exception e) {
                try {
                    return Integer.valueOf(text.trim());
                } catch (Exception ignore) {
                    return null;
                }
            }
        }
        if (isLong()) {
            try {
                return IdsUtils.decryptLong(text);
            } catch (Exception e) {
                try {
                    return Long.valueOf(text.trim());
                } catch (Exception ignore) {
                    return null;
                }
            }
        }
        try {
            return IdsUtils.decryptLong(text);
        } catch (Exception e) {
            if (deserializer != null) {
                return deserializer.deserialize(p, ctxt);
            }
            return null;
        }
    }

    private boolean isInteger() {
        return type != null && type.getTypeName().contains("Integer");
    }

    private boolean isLong() {
        return type != null && type.getTypeName().contains("Long");
    }
}
