package com.itxinfei.xftt.common.kafka.messages;

import com.itxinfei.xftt.common.kafka.KafkaMessage;
import com.itxinfei.xftt.model.mess.admin.SubmitArticleAuto;

public class SubmitArticleAuthMessage extends KafkaMessage<SubmitArticleAuto> {

    public SubmitArticleAuthMessage(){}
    public SubmitArticleAuthMessage(SubmitArticleAuto data){
        super(data);
    }

    @Override
    public String getType() {
        return "submit-article-auth";
    }
}
