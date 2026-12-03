package com.itxinfei.xftt.common.kafka.messages.behavior;

import com.itxinfei.xftt.common.kafka.KafkaMessage;
import com.itxinfei.xftt.model.behavior.pojos.ApLikesBehavior;

public class UserLikesMessage extends KafkaMessage<ApLikesBehavior> {

    public UserLikesMessage(){}

    public UserLikesMessage(ApLikesBehavior data){
        super(data);
    }

    @Override
    public String getType() {
        return "user-likes";
    }
}
