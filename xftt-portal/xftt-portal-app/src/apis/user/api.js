function Api(){
    var vue;
}
Api.prototype = {
    setVue : function(vue){
        this.vue = vue;
    },
    // 用户中心统计 + 当前用户资料
    center : function(){
        let url = this.vue.$config.urls.get('user_center')
        return new Promise((resolve, reject) => {
            this.vue.$request.get(url).then((d)=>{
                resolve(d);
            }).catch((e)=>{
                reject(e);
            })
        })
    },
    // 关注列表
    follows : function(page,size){
        let url = this.vue.$config.urls.get('user_follows')
        return new Promise((resolve, reject) => {
            this.vue.$request.get(url,{page:page,size:size}).then((d)=>{
                resolve(d);
            }).catch((e)=>{
                reject(e);
            })
        })
    },
    // 粉丝列表
    fans : function(page,size){
        let url = this.vue.$config.urls.get('user_fans')
        return new Promise((resolve, reject) => {
            this.vue.$request.get(url,{page:page,size:size}).then((d)=>{
                resolve(d);
            }).catch((e)=>{
                reject(e);
            })
        })
    },
    // 收藏文章列表
    collections : function(page,size){
        let url = this.vue.$config.urls.get('user_collections')
        return new Promise((resolve, reject) => {
            this.vue.$request.get(url,{page:page,size:size}).then((d)=>{
                resolve(d);
            }).catch((e)=>{
                reject(e);
            })
        })
    },
    // 资料编辑（APP-F12）
    profile : function(data){
        let url = this.vue.$config.urls.get('user_profile')
        return new Promise((resolve, reject) => {
            this.vue.$request.post(url,data).then((d)=>{
                resolve(d);
            }).catch((e)=>{
                reject(e);
            })
        })
    }
}

export default new Api()
