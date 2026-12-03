package com.itxinfei.xftt.common.kafka.messages;

import com.itxinfei.xftt.common.kafka.KafkaMessage;
import com.itxinfei.xftt.model.mess.app.UpdateArticle;

public class UpdateArticleMessage extends KafkaMessage<UpdateArticle> {

    public UpdateArticleMessage(){}

    public UpdateArticleMessage(UpdateArticle data){
        super(data);
    }

    @Override
    public String getType() {
        return "update-article";
    }
}
