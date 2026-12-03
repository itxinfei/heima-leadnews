package com.itxinfei.xftt.common.kafka.messages.app;

import com.itxinfei.xftt.common.kafka.KafkaMessage;
import com.itxinfei.xftt.model.article.pojos.ApHotArticles;

public class ApHotArticleMessage extends KafkaMessage<ApHotArticles> {

    public ApHotArticleMessage(){}

    public ApHotArticleMessage(ApHotArticles data){
        super(data);
    }

    @Override
    public String getType() {
        return "hot-article";
    }
}
