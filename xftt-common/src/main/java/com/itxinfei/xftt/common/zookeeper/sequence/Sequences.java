package com.itxinfei.xftt.common.zookeeper.sequence;

import com.itxinfei.xftt.common.zookeeper.ZookeeperClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class Sequences {

    @Autowired
    private ZookeeperClient client;

    public Long sequenceApLikes(){
        return this.client.sequence(ZkSequenceEnum.AP_LIKES);
    }

    public Long sequenceApReadBehavior(){
        return this.client.sequence(ZkSequenceEnum.AP_READ_BEHAVIOR);
    }

    public Long sequenceApCollection(){
        return this.client.sequence(ZkSequenceEnum.AP_COLLECTION);
    }

    public Long sequenceApUserFollow(){return this.client.sequence(ZkSequenceEnum.AP_USER_FOLLOW);}

    public Long sequenceApUserFan(){return this.client.sequence(ZkSequenceEnum.AP_USER_FAN);}

    public Long sequenceApBehaviorEntry(){return this.client.sequence(ZkSequenceEnum.AP_BEHAVIOR_ENTRY);}

    public Long sequenceApUnlikes(){return this.client.sequence(ZkSequenceEnum.AP_UNLIKES);}

    public Long sequenceApFollowBehavior(){return this.client.sequence(ZkSequenceEnum.AP_FOLLOW_BEHAVIOR);}

    public Long sequenceApShowBehavior(){return this.client.sequence(ZkSequenceEnum.AP_SHOW_BEHAVIOR);}

    /** APP 用户消息主键 */
    public Long sequenceApUserMessage(){return this.client.sequence(ZkSequenceEnum.AP_USER_MESSAGE);}
}
