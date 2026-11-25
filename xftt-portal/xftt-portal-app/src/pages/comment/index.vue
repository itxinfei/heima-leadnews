<template>
    <div class="comment-page">
        <div class="topbar">
            <text class="back" @click="goBack">&#xf053;</text>
            <text class="title">评论</text>
            <text class="count">{{comments.length}}</text>
        </div>
        <scroller class="scroller" show-scrollbar="true">
            <div class="comment-item" v-for="c in comments" :key="c.id">
                <div class="c-main">
                    <text class="c-author">{{c.author_name || '匿名'}}</text>
                    <text class="c-content">{{c.content}}</text>
                    <div class="c-tools">
                        <text class="c-time">{{c.created_time}}</text>
                        <text class="c-like" @click="like(c)">赞 {{c.likes || 0}}</text>
                        <text class="c-reply-btn" @click="toggleReplies(c)">回复{{c.reply ? '(' + c.reply + ')' : ''}}</text>
                    </div>
                </div>
                <div class="replies" v-if="c.showReplies">
                    <div class="reply-item" v-for="r in c.replies" :key="r.id">
                        <text class="r-author">{{r.author_name || '匿名'}}</text>
                        <text class="r-content">{{r.content}}</text>
                    </div>
                    <text class="no-reply" v-if="c.replies.length === 0">暂无回复</text>
                </div>
                <div class="reply-box" v-if="c.replying">
                    <input class="ipt" :value="c.draft" @input="onReplyDraft(c, $event)" :placeholder="'回复 @' + (c.author_name || '匿名')"/>
                    <text class="send" @click="sendReply(c)">发送</text>
                </div>
            </div>
            <text class="empty" v-if="comments.length === 0">还没有评论，来抢沙发</text>
        </scroller>
        <div class="bottom">
            <input class="ipt" :value="draft" @input="onDraft" placeholder="写评论..."/>
            <text class="send" @click="send">发布</text>
        </div>
    </div>
</template>

<script>
    import Api from '@/apis/comment/api'

    const modal = weex.requireModule("modal")

    export default {
        name: 'comment',
        props: ['id'],
        data() {
            return {
                comments: [],
                draft: ''
            }
        },
        created() {
            Api.setVue(this)
            this.load()
        },
        methods: {
            load() {
                Api.list(this.id).then((d) => {
                    if (d.code == 0) {
                        this.comments = (d.data || []).map((c) => {
                            c.replies = []
                            c.showReplies = false
                            c.replying = false
                            c.draft = ''
                            c.liked = false
                            return c
                        })
                    } else {
                        modal.toast({ message: d.error_message || '评论加载失败', duration: 3 })
                    }
                }).catch((e) => {
                    console.log(e)
                })
            },
            requireLogin() {
                return this.$store.getToken().then((token) => {
                    if (!token) {
                        this.$router.replace({ name: 'login' })
                        return false
                    }
                    return true
                }).catch(() => {
                    this.$router.replace({ name: 'login' })
                    return false
                })
            },
            onDraft(e) {
                this.draft = e.value
            },
            onReplyDraft(c, e) {
                c.draft = e.value
            },
            send() {
                let _this = this
                this.requireLogin().then((ok) => {
                    if (!ok) { return }
                    let content = (_this.draft || '').trim()
                    if (!content) {
                        modal.toast({ message: '评论内容不能为空', duration: 3 })
                        return
                    }
                    Api.create({ entry_id: _this.id, content: content }).then((d) => {
                        if (d.code == 0) {
                            _this.draft = ''
                            modal.toast({ message: '发表成功', duration: 3 })
                            _this.load()
                        } else {
                            modal.toast({ message: d.error_message || '发表失败', duration: 3 })
                        }
                    }).catch((e) => {
                        console.log(e)
                    })
                })
            },
            like(c) {
                if (c.liked) {
                    modal.toast({ message: '已点过赞', duration: 2 })
                    return
                }
                Api.like({ id: c.id }).then((d) => {
                    if (d.code == 0) {
                        c.liked = true
                        c.likes = (c.likes || 0) + 1
                    } else {
                        modal.toast({ message: d.error_message || '点赞失败', duration: 3 })
                    }
                }).catch((e) => {
                    console.log(e)
                })
            },
            toggleReplies(c) {
                c.showReplies = !c.showReplies
                if (c.showReplies && c.replies.length === 0) {
                    Api.replyList(c.id).then((d) => {
                        if (d.code == 0) {
                            c.replies = d.data || []
                        }
                    }).catch((e) => {
                        console.log(e)
                    })
                }
                //点击“回复”同时展开回复输入框
                if (c.showReplies) {
                    c.replying = true
                }
            },
            sendReply(c) {
                let _this = this
                this.requireLogin().then((ok) => {
                    if (!ok) { return }
                    let content = (c.draft || '').trim()
                    if (!content) {
                        modal.toast({ message: '回复内容不能为空', duration: 3 })
                        return
                    }
                    Api.reply({ comment_id: c.id, content: content }).then((d) => {
                        if (d.code == 0) {
                            c.draft = ''
                            c.replying = false
                            modal.toast({ message: '回复成功', duration: 3 })
                            _this.load()
                        } else {
                            modal.toast({ message: d.error_message || '回复失败', duration: 3 })
                        }
                    }).catch((e) => {
                        console.log(e)
                    })
                })
            },
            goBack() {
                this.$router.back()
            }
        }
    }
</script>

<style scoped>
    .comment-page{
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        width: 750px;
        flex-direction: column;
    }
    .topbar{
        height: 90px;
        flex-direction: row;
        align-items: center;
        padding: 0px 20px;
        background-color: #ffffff;
        border-bottom-width: 1px;
        border-bottom-color: #eeeeee;
    }
    .back{
        font-size: 44px;
        color: #383839;
        width: 80px;
    }
    .title{
        flex: 1;
        font-size: 34px;
        color: #383839;
        font-weight: bold;
        text-align: center;
    }
    .count{
        font-size: 26px;
        color: #b5b5b5;
        width: 80px;
        text-align: right;
    }
    .scroller{
        flex: 1;
        width: 750px;
        background-color: #f5f5f5;
    }
    .comment-item{
        background-color: #ffffff;
        margin-bottom: 10px;
        padding: 20px;
    }
    .c-author{
        font-size: 26px;
        color: #b5b5b5;
    }
    .c-content{
        font-size: 30px;
        color: #222222;
        margin-top: 12px;
    }
    .c-tools{
        flex-direction: row;
        align-items: center;
        margin-top: 15px;
    }
    .c-time{
        font-size: 22px;
        color: #b5b5b5;
        flex: 1;
    }
    .c-like{
        font-size: 24px;
        color: #b5b5b5;
        margin-right: 30px;
    }
    .c-reply-btn{
        font-size: 24px;
        color: #3194FF;
    }
    .replies{
        margin-top: 15px;
        padding: 15px;
        background-color: #f7f7f7;
        border-radius: 8px;
    }
    .reply-item{
        flex-direction: row;
        margin-bottom: 12px;
    }
    .r-author{
        font-size: 24px;
        color: #3194FF;
        margin-right: 12px;
    }
    .r-content{
        font-size: 26px;
        color: #383839;
        flex: 1;
    }
    .no-reply{
        font-size: 24px;
        color: #b5b5b5;
    }
    .reply-box{
        flex-direction: row;
        align-items: center;
        margin-top: 15px;
    }
    .bottom{
        height: 100px;
        flex-direction: row;
        align-items: center;
        padding: 0px 20px;
        background-color: #ffffff;
        border-top-width: 1px;
        border-top-color: #eeeeee;
    }
    .ipt{
        flex: 1;
        height: 70px;
        background-color: #f5f5f5;
        border-radius: 35px;
        padding-left: 25px;
        font-size: 26px;
        color: #383839;
        margin-right: 20px;
    }
    .send{
        font-size: 28px;
        color: #ffffff;
        background-color: #d43c33;
        padding: 15px 30px;
        border-radius: 30px;
    }
    .empty{
        font-size: 26px;
        color: #b5b5b5;
        text-align: center;
        padding: 60px 0px;
    }
</style>
