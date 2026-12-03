package com.itxinfei.xftt.common.kafkastream;

import org.apache.kafka.streams.StreamsBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * KafkaStreamListener扫描和实例化成KafkaStreamProcessor.doAction的返回类，完成监听器实际注册的过程
 */
@Component
public class KafkaStreamListenerFactory implements InitializingBean {

    Logger logger = LoggerFactory.getLogger(KafkaStreamListenerFactory.class);

    @Autowired
    DefaultListableBeanFactory defaultListableBeanFactory;

    /**
     * 初始化完成后自动调用
     */
    @Override
    public void afterPropertiesSet() {
        Map<String, KafkaStreamListener> map = defaultListableBeanFactory.getBeansOfType(KafkaStreamListener.class);
        logger.warn("kafka stream listener scan size={}", map.size());
        if (map.isEmpty()) {
            logger.error("no KafkaStreamListener bean found, kafka streams will not work");
            return;
        }
        StreamsBuilder streamsBuilder = defaultListableBeanFactory.getBean(StreamsBuilder.class);
        for (String key : map.keySet()) {
            KafkaStreamListener k = map.get(key);
            KafkaStreamProcessor processor = new KafkaStreamProcessor(streamsBuilder,k);
            String beanName = k.getClass().getSimpleName()+"AutoProcessor" ;
            defaultListableBeanFactory.registerSingleton(beanName,processor.doAction());
            logger.warn("add kafka stream auto listener [{}] consume=[{}] send=[{}]",
                    beanName, k.listenerTopic(), k.sendTopic());
        }
    }

}
