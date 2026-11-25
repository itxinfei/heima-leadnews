<template>
    <div class="my-page">
        <scroller class="scroller" show-scrollbar="true">
            <!-- 头部：头像 / 昵称 / 统计 -->
            <div class="header">
                <image class="avatar" :src="user.image || defaultAvatar"></image>
                <div class="meta">
                    <text class="name">{{user.name || '未设置昵称'}}</text>
                    <text class="phone" v-if="user.phone">{{user.phone}}</text>
                    <text class="cert" v-if="user.isCertification">已认证</text>
                </div>
                <wxc-button class="edit-btn" text="编辑资料" size="small" @wxcButtonClicked="toggleEdit"></wxc-button>
            </div>

            <div class="stats">
                <div class="stat" @click="openList('follows')">
                    <text class="num">{{stats.follows || 0}}</text>
                    <text class="label">关注</text>
                </div>
                <div class="stat" @click="openList('fans')">
                    <text class="num">{{stats.fans || 0}}</text>
                    <text class="label">粉丝</text>
                </div>
                <div class="stat" @click="openList('collections')">
                    <text class="num">{{stats.collections || 0}}</text>
                    <text class="label">收藏</text>
                </div>
            </div>

            <!-- APP-F12 资料编辑 -->
            <div class="edit" v-if="editing">
                <input class="ipt" :value="form.name" @input="onInput('name',$event)" placeholder="昵称"/>
                <input class="ipt" :value="form.image" @input="onInput('image',$event)" placeholder="头像地址"/>
                <div class="sex-row">
                    <text :class="form.sex ? 'sex active' : 'sex'" @click="form.sex = true">男</text>
                    <text :class="form.sex ? 'sex' : 'sex active'" @click="form.sex = false">女</text>
                </div>
                <wxc-button class="save-btn" text="保存" @wxcButtonClicked="save"></wxc-button>
            </div>

            <!-- 关注/粉丝/收藏列表 -->
            <div class="list" v-if="listTitle">
                <div class="list-header">
                    <text class="list-title">{{listTitle}}</text>
                    <text class="list-close" @click="closeList">关闭</text>
                </div>
                <div class="list-item" v-for="item in list" :key="item.id || item.articleId">
                    <div class="item-main" v-if="listType === 'collections'" @click="openArticle(item)">
                        <text class="item-title">{{item.title}}</text>
                        <text class="item-sub">{{item.authorName}} · {{item.collectionTime}}</text>
                    </div>
                    <div class="item-main" v-else>
                        <text class="item-title">{{listType === 'follows' ? item.followName : item.fansName}}</text>
                    </div>
                </div>
                <text class="empty" v-if="list.length === 0">暂无数据</text>
            </div>
        </scroller>
    </div>
</template>

<script>
    import Api from '@/apis/user/api'
    import { WxcButton } from 'weex-ui'

    const modal = weex.requireModule("modal")

    export default {
        name: 'my',
        components: { WxcButton },
        data() {
            return {
                defaultAvatar: 'https://p3.pstatp.com/thumb/1480/7186611868',
                user: {},
                stats: {},
                editing: false,
                form: { name: '', image: '', sex: true },
                listTitle: '',
                listType: '',
                list: []
            }
        },
        created() {
            Api.setVue(this)
            // 未登录跳转登录页
            this.$store.getToken().then((token) => {
                if (!token) {
                    this.$router.replace({ name: 'login' })
                    return
                }
                this.loadCenter()
            }).catch(() => {
                this.$router.replace({ name: 'login' })
            })
        },
        methods: {
            loadCenter() {
                Api.center().then((d) => {
                    if (d.code == 0) {
                        this.stats = d.data
                        this.user = d.data.user || {}
                        this.form.name = this.user.name || ''
                        this.form.image = this.user.image || ''
                        this.form.sex = this.user.sex == null ? true : this.user.sex
                    } else {
                        modal.toast({ message: d.error_message || '加载失败', duration: 3 })
                    }
                }).catch((e) => {
                    console.log(e)
                })
            },
            toggleEdit() {
                this.editing = !this.editing
            },
            onInput(key, e) {
                this.form[key] = e.value
            },
            save() {
                if (!this.form.name) {
                    modal.toast({ message: '昵称不能为空', duration: 3 })
                    return
                }
                Api.profile({
                    name: this.form.name,
                    image: this.form.image,
                    sex: this.form.sex
                }).then((d) => {
                    if (d.code == 0) {
                        this.editing = false
                        modal.toast({ message: '保存成功', duration: 3 })
                        this.loadCenter()
                    } else {
                        modal.toast({ message: d.error_message || '保存失败', duration: 3 })
                    }
                }).catch((e) => {
                    console.log(e)
                })
            },
            openList(type) {
                this.listType = type
                this.listTitle = type === 'follows' ? '我的关注' : (type === 'fans' ? '我的粉丝' : '我的收藏')
                let p
                if (type === 'follows') {
                    p = Api.follows(1, 20)
                } else if (type === 'fans') {
                    p = Api.fans(1, 20)
                } else {
                    p = Api.collections(1, 20)
                }
                p.then((d) => {
                    if (d.code == 0) {
                        this.list = d.data || []
                    } else {
                        modal.toast({ message: d.error_message || '加载失败', duration: 3 })
                    }
                }).catch((e) => {
                    console.log(e)
                })
            },
            closeList() {
                this.listTitle = ''
                this.listType = ''
                this.list = []
            },
            openArticle(item) {
                let ims = []
                if (item.images) {
                    ims = item.images.replace(/[\[\]]/ig, '').split(',')
                }
                this.$router.push({
                    name: 'article-info',
                    params: {
                        id: item.articleId,
                        title: item.title,
                        comment: 0,
                        authorId: item.authorId,
                        source: item.authorName,
                        date: item.publishTime || item.collectionTime,
                        type: ims.length == 2 ? 1 : ims.length,
                        image: ims,
                        icon: '\uf06d'
                    }
                })
            }
        }
    }
</script>

<style scoped>
    .my-page{
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        width: 750px;
    }
    .scroller{
        flex: 1;
        width: 750px;
    }
    .header{
        height: 320px;
        padding: 60px 30px 30px;
        background-color: #d43c33;
        flex-direction: row;
        align-items: center;
    }
    .avatar{
        width: 140px;
        height: 140px;
        border-radius: 140px;
        border-width: 4px;
        border-color: #ffffff;
    }
    .meta{
        flex: 1;
        flex-direction: column;
        margin-left: 25px;
    }
    .name{
        font-size: 38px;
        color: #ffffff;
        font-weight: bold;
    }
    .phone{
        font-size: 24px;
        color: #ffd9d0;
        margin-top: 10px;
    }
    .cert{
        font-size: 22px;
        color: #ffffff;
        background-color: #b22a22;
        margin-top: 12px;
        padding: 4px 12px;
        border-radius: 14px;
    }
    .edit-btn{
        align-self: flex-start;
    }
    .stats{
        flex-direction: row;
        background-color: #ffffff;
        padding: 25px 0px;
    }
    .stat{
        flex: 1;
        flex-direction: column;
        align-items: center;
    }
    .num{
        font-size: 38px;
        color: #383839;
        font-weight: bold;
    }
    .label{
        font-size: 24px;
        color: #b5b5b5;
        margin-top: 8px;
    }
    .edit{
        margin: 20px;
        padding: 20px;
        background-color: #ffffff;
        border-radius: 10px;
    }
    .ipt{
        height: 80px;
        border-bottom-width: 1px;
        border-bottom-color: #eeeeee;
        font-size: 28px;
        color: #383839;
        margin-bottom: 15px;
    }
    .sex-row{
        flex-direction: row;
        margin: 15px 0px;
    }
    .sex{
        font-size: 28px;
        color: #b5b5b5;
        padding: 8px 30px;
        border-width: 1px;
        border-color: #dddddd;
        border-radius: 20px;
        margin-right: 20px;
    }
    .sex.active{
        color: #d43c33;
        border-color: #d43c33;
    }
    .save-btn{
        margin-top: 10px;
    }
    .list{
        margin: 20px;
        background-color: #ffffff;
        border-radius: 10px;
        padding: 10px 20px 20px;
    }
    .list-header{
        flex-direction: row;
        align-items: center;
        padding: 20px 0px;
        border-bottom-width: 1px;
        border-bottom-color: #eeeeee;
    }
    .list-title{
        flex: 1;
        font-size: 30px;
        color: #383839;
        font-weight: bold;
    }
    .list-close{
        font-size: 24px;
        color: #b5b5b5;
    }
    .list-item{
        flex-direction: row;
        padding: 20px 0px;
        border-bottom-width: 1px;
        border-bottom-color: #f2f2f2;
    }
    .item-main{
        flex: 1;
        flex-direction: column;
    }
    .item-title{
        font-size: 28px;
        color: #222222;
        lines: 1;
        text-overflow: ellipsis;
    }
    .item-sub{
        font-size: 22px;
        color: #b5b5b5;
        margin-top: 8px;
    }
    .empty{
        font-size: 26px;
        color: #b5b5b5;
        text-align: center;
        padding: 40px 0px;
    }
</style>
