function Api(){
    var vue;
}
Api.prototype = {
    setVue : function(vue){
        this.vue = vue;
    },
    // 评论列表（articleId 为加密串）
    list : function(articleId){
        let url = this.vue.$config.urls.get('comment_list')
        return new Promise((resolve, reject) => {
            this.vue.$request.get(url,{articleId:articleId}).then((d)=>{
                resolve(d);
            }).catch((e)=>{
                reject(e);
            })
        })
    },
    // 发表评论
    create : function(data){
        let url = this.vue.$config.urls.get('comment_create')
        return new Promise((resolve, reject) => {
            this.vue.$request.post(url,data).then((d)=>{
                resolve(d);
            }).catch((e)=>{
                reject(e);
            })
        })
    },
    // 评论点赞
    like : function(data){
        let url = this.vue.$config.urls.get('comment_like')
        return new Promise((resolve, reject) => {
            this.vue.$request.post(url,data).then((d)=>{
                resolve(d);
            }).catch((e)=>{
                reject(e);
            })
        })
    },
    // 发表回复（APP-F13）
    reply : function(data){
        let url = this.vue.$config.urls.get('comment_reply')
        return new Promise((resolve, reject) => {
            this.vue.$request.post(url,data).then((d)=>{
                resolve(d);
            }).catch((e)=>{
                reject(e);
            })
        })
    },
    // 回复列表（APP-F13）
    replyList : function(commentId){
        let url = this.vue.$config.urls.get('comment_reply_list')
        return new Promise((resolve, reject) => {
            this.vue.$request.get(url,{commentId:commentId}).then((d)=>{
                resolve(d);
            }).catch((e)=>{
                reject(e);
            })
        })
    }
}

export default new Api()
