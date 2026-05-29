<template>
  <div class="wrap">
    <el-card v-if="game" class="panel">
      <div class="top-info">
        <img class="icon" :src="coverSrc" :alt="game.gameName" />
        <div class="meta">
          <h2 class="title">{{ game.gameName }}</h2>
          <div class="badges">
            <span class="badge light">安全认证</span>
            <span class="badge" v-if="game.isHot === 1">热门</span>
            <span class="badge" v-if="game.isNew === 1">新游</span>
            <span class="badge" v-for="t in game.tags || []" :key="t.id">{{ t.tagName }}</span>
          </div>
          <div class="stats">
            <div class="stat-item"><div class="k">评分</div><div class="v">{{ game.avgRating || 0 }}</div></div>
            <div class="stat-item"><div class="k">点赞</div><div class="v">{{ game.likeCount || 0 }}</div></div>
            <div class="stat-item"><div class="k">收藏</div><div class="v">{{ game.favoriteCount || 0 }}</div></div>
            <div class="stat-item"><div class="k">评论</div><div class="v">{{ game.commentCount || 0 }}</div></div>
          </div>
        </div>
        <div class="actions">
          <el-button type="primary" class="install-btn" @click="goWeb">立即安装</el-button>
          <el-button :type="game && game.liked ? 'danger' : 'default'" @click="toggleLike">点赞</el-button>
          <el-button :type="game && game.favorited ? 'warning' : 'default'" @click="toggleFavorite">收藏</el-button>
          <div class="rate-line">
            <span>评分：</span>
            <el-rate :value="myRateValue" :max="5" allow-half @change="rateGame" />
          </div>
        </div>
      </div>

      <div class="middle">
        <div class="tabs">
          <span class="tab" :class="{ active: middleTab === 'detail' }" @click="middleTab = 'detail'">详情</span>
          <span class="tab" :class="{ active: middleTab === 'comment' }" @click="middleTab = 'comment'">评论 {{ commentCountDisplay }}</span>
        </div>
        <el-carousel v-if="middleTab === 'detail'" :interval="3500" indicator-position="none" arrow="always" height="220px">
          <el-carousel-item v-for="(group,idx) in detailImageGroups" :key="idx">
            <div class="detail-row">
              <div class="detail-img-wrap" v-for="(img,subIdx) in group" :key="`${idx}-${subIdx}`">
                <img class="detail-img" :src="imgSrc(img)" />
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
        <div v-else class="comment-view comment-dark">
          <div class="comment-editor comment-editor-dark">
            <el-input
              v-model="newComment"
              type="textarea"
              :rows="3"
              maxlength="500"
              show-word-limit
              placeholder="写下你对这款游戏的评价..."
              class="dark-input"
            />
            <el-button type="primary" class="comment-submit-btn" style="margin-top:10px;" @click="submitComment">发布评论</el-button>
          </div>
          <div class="comment-toolbar comment-toolbar-dark">
            <span
              class="sort-item"
              :class="{ active: commentSort === 'latest' }"
              @click="commentSort = 'latest'"
            >全部</span>
            <span
              class="sort-item"
              :class="{ active: commentSort === 'hot' }"
              @click="commentSort = 'hot'"
            >热门</span>
          </div>
          <div class="comment-list comment-list-dark">
            <div class="comment-card" v-for="c in sortedRootComments" :key="c.id" :id="'comment-' + c.id">
              <div class="comment-row root-row">
                <img class="avatar" :src="avatarSrc(c.avatarUrl)" />
                <div class="comment-main">
                  <div class="comment-head">
                    <div class="author">{{ c.nickname || c.username || '用户' }}</div>
                  </div>
                  <div class="meta-line">
                    <span class="time">{{ formatCommentTime(c.createdAt) }}</span>
                    <span class="dot">·</span>
                    <span class="region">{{ regionFor(c) }}</span>
                  </div>
                  <div class="content">{{ c.content }}</div>
                  <div class="action-bar">
                    <span class="act" @click="toggleReplyBox(c.id)">回复</span>
                    <span class="act" @click="shareComment(c)">分享</span>
                    <span class="act like-act" :class="{ liked: c.liked }" @click="toggleCommentLike(c)">
                      点赞 {{ c.likeCount != null ? c.likeCount : 0 }}
                    </span>
                    <span class="act star-act" :class="{ starred: isCommentStarred(c) }" @click="toggleCommentStar(c)">收藏</span>
                    <span v-if="isMine(c)" class="act danger-act" @click="deleteComment(c)">删除</span>
                  </div>

                  <div class="reply-list" v-if="c.children && c.children.length">
                    <div class="reply-item" v-for="r in visibleReplies(c)" :key="r.id" :id="'comment-' + r.id">
                      <img class="reply-avatar" :src="avatarSrc(r.avatarUrl)" />
                      <div class="reply-main">
                        <div class="comment-head">
                          <div class="author reply-author">
                            <template v-if="r.replyToUserId">
                              {{ r.nickname || r.username || '用户' }}
                              <span class="reply-arrow">▶</span>
                              {{ r.replyToNickname || r.replyToUsername || '用户' }}
                            </template>
                            <template v-else>{{ r.nickname || r.username || '用户' }}</template>
                          </div>
                        </div>
                        <div class="meta-line">
                          <span class="time">{{ formatCommentTime(r.createdAt) }}</span>
                          <span class="dot">·</span>
                          <span class="region">{{ regionFor(r) }}</span>
                        </div>
                        <div class="content">{{ r.content }}</div>
                        <div class="action-bar reply-actions">
                          <span class="act" @click="openReplyTo(c.id, r)">回复</span>
                          <span class="act" @click="shareComment(r)">分享</span>
                          <span class="act like-act" :class="{ liked: r.liked }" @click="toggleCommentLike(r)">
                            点赞 {{ r.likeCount != null ? r.likeCount : 0 }}
                          </span>
                          <span class="act star-act" :class="{ starred: isCommentStarred(r) }" @click="toggleCommentStar(r)">收藏</span>
                          <span v-if="isMine(r)" class="act danger-act" @click="deleteComment(r)">删除</span>
                        </div>
                      </div>
                    </div>
                    <div class="reply-toggle" v-if="c.children.length > defaultReplyVisible">
                      <span class="act" @click="toggleReplyExpand(c.id)">
                        {{ isReplyExpanded(c.id) ? '收起回复' : `展开更多 · 共${c.children.length}条` }}
                      </span>
                    </div>
                  </div>

                  <div class="reply-editor" v-if="showReplyBoxMap[c.id]">
                    <el-input
                      v-model="replyTextMap[c.id]"
                      type="textarea"
                      :rows="2"
                      maxlength="300"
                      show-word-limit
                      :placeholder="replyPlaceholderMap[c.id] || '输入回复内容...'"
                      class="dark-input"
                    />
                    <el-button type="primary" size="mini" class="comment-submit-btn" style="margin-top:8px;" @click="submitReply(c, replyTargetMap[c.id] || null)">发布回复</el-button>
                  </div>
                </div>
              </div>
            </div>
            <div v-if="sortedRootComments.length === 0 && !commentsLoading" class="loading empty-hint">暂无评论</div>
            <div v-if="commentsLoading" class="loading">加载中...</div>
          </div>
          <div class="comment-page-footer" v-if="sortedRootComments.length > 0 || hasMoreCommentRoots">
            <span
              v-if="hasMoreCommentRoots"
              class="footer-act"
              :class="{ disabled: commentsLoading }"
              @click="loadMoreComments"
            >展开更多</span>
            <span v-if="hasMoreCommentRoots && commentPage > 1" class="footer-sep">|</span>
            <span
              v-if="commentPage > 1"
              class="footer-act"
              :class="{ disabled: commentsLoading }"
              @click="collapseComments"
            >收起</span>
          </div>
        </div>
      </div>

      <div class="desc">
        <h3>简介</h3>
        <div class="text">{{ game.gameDescription || '暂无简介' }}</div>
      </div>
    </el-card>
    <div v-else class="loading">加载中...</div>
  </div>
</template>

<script>
import {
  apiCreateGameComment,
  apiDeleteGameComment,
  apiGameComments,
  apiGameDetail,
  apiMe,
  apiRateGame,
  apiToggleGameCommentLike,
  apiToggleGameFavorite,
  apiToggleGameLike
} from '../api'
import { getToken } from '../utils/auth'

export default {
  name: 'GameDetail',
  data() {
    return {
      game: null,
      comments: [],
      currentUserId: null,
      newComment: '',
      replyTextMap: {},
      showReplyBoxMap: {},
      replyExpandMap: {},
      replyTargetMap: {},
      replyPlaceholderMap: {},
      defaultReplyVisible: 2,
      commentSort: 'latest',
      middleTab: 'detail',
      commentTotalRoots: null,
      commentPage: 1,
      commentPageSize: 6,
      commentsLoading: false,
      commentStarIds: []
    }
  },
  computed: {
    coverSrc() {
      const u = this.game && this.game.coverUrl ? String(this.game.coverUrl) : ''
      if (!u) return ''
      if (/^https?:\/\//i.test(u)) return u
      const filename = u.split('/').pop()
      return `http://localhost:8080/api/uploads/covers/${filename}`
    },
    detailImages() {
      const list = this.game && Array.isArray(this.game.detailImages) ? this.game.detailImages : []
      return list.length ? list : [this.game ? this.game.coverUrl : '']
    },
    detailImageGroups() {
      const arr = (this.detailImages || []).filter(Boolean)
      if (!arr.length) return [[]]
      const groups = []
      for (let i = 0; i < arr.length; i += 3) {
        groups.push(arr.slice(i, i + 3))
      }
      return groups
    },
    myRateValue() {
      return this.game && this.game.myRating ? Number(this.game.myRating) : 0
    },
    commentCountDisplay() {
      if (this.game && this.game.commentCount != null) return Number(this.game.commentCount)
      if (this.commentTotalRoots != null) return Number(this.commentTotalRoots)
      return 0
    },
    hasMoreCommentRoots() {
      const total = Number(this.commentTotalRoots) || 0
      return this.rootComments.length < total
    },
    rootComments() {
      return (this.comments || []).filter(c => !c.parentId || Number(c.parentId) === 0)
    },
    sortedRootComments() {
      const arr = [...this.rootComments]
      if (this.commentSort === 'hot') {
        arr.sort((a, b) => {
          const hotA = Number(a.likeCount || 0) * 10 + Number((a.children || []).length)
          const hotB = Number(b.likeCount || 0) * 10 + Number((b.children || []).length)
          if (hotB !== hotA) return hotB - hotA
          return Number(b.id || 0) - Number(a.id || 0)
        })
        return arr
      }
      arr.sort((a, b) => Number(b.id || 0) - Number(a.id || 0))
      return arr
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      const id = this.$route.params.id
      await this.loadCurrentUser()
      const res = await apiGameDetail(id)
      if (res.code === 0) this.game = res.data
      this.loadCommentStars()
      await this.loadComments({ reset: true })
      this.$nextTick(() => this.scrollToCommentHash())
    },
    async loadCurrentUser() {
      if (!getToken()) {
        this.currentUserId = null
        return
      }
      try {
        const res = await apiMe()
        if (res.code === 0 && res.data && res.data.id) this.currentUserId = Number(res.data.id)
      } catch (e) {
        this.currentUserId = null
      }
    },
    scrollToCommentHash() {
      const h = (this.$route && this.$route.hash) || (typeof window !== 'undefined' ? window.location.hash : '')
      if (!h || !String(h).startsWith('#comment-')) return
      const el = document.querySelector(h)
      if (el && el.scrollIntoView) {
        el.scrollIntoView({ behavior: 'smooth', block: 'center' })
        this.middleTab = 'comment'
      }
    },
    loadCommentStars() {
      const id = this.$route.params.id
      const key = `game_comment_stars_${id}`
      try {
        const raw = localStorage.getItem(key)
        this.commentStarIds = raw ? JSON.parse(raw) : []
        if (!Array.isArray(this.commentStarIds)) this.commentStarIds = []
      } catch (e) {
        this.commentStarIds = []
      }
    },
    saveCommentStars() {
      const id = this.$route.params.id
      const key = `game_comment_stars_${id}`
      localStorage.setItem(key, JSON.stringify(this.commentStarIds))
    },
    isCommentStarred(c) {
      return this.commentStarIds.includes(Number(c.id))
    },
    toggleCommentStar(c) {
      const id = Number(c.id)
      const idx = this.commentStarIds.indexOf(id)
      if (idx >= 0) {
        this.commentStarIds.splice(idx, 1)
        this.$message.success('已取消收藏')
      } else {
        this.commentStarIds.push(id)
        this.$message.success('已收藏')
      }
      this.saveCommentStars()
    },
    formatCommentTime(iso) {
      if (!iso) return ''
      const t = new Date(String(iso).replace(/-/g, '/')).getTime()
      if (Number.isNaN(t)) return String(iso).slice(0, 16)
      const diff = Date.now() - t
      const sec = Math.floor(diff / 1000)
      if (sec < 60) return '刚刚'
      const min = Math.floor(sec / 60)
      if (min < 60) return `${min}分钟前`
      const h = Math.floor(min / 60)
      if (h < 24) return `${h}小时前`
      const d = Math.floor(h / 24)
      if (d < 30) return `${d}天前`
      return String(iso).slice(0, 10)
    },
    regionFor(c) {
      const REGIONS = ['北京', '天津', '河北', '山西', '内蒙古', '辽宁', '吉林', '黑龙江', '上海', '江苏', '浙江', '安徽', '福建', '江西', '山东', '河南', '湖北', '湖南', '广东', '广西', '海南', '重庆', '四川', '贵州', '云南', '西藏', '陕西', '甘肃', '青海', '宁夏', '新疆']
      const uid = Number(c && c.userId) || Number(c && c.id) || 0
      return REGIONS[Math.abs(uid) % REGIONS.length]
    },
    async shareComment(c) {
      const path = this.$route.path
      const url = `${window.location.origin}${path}#comment-${c.id}`
      try {
        if (navigator.share) {
          await navigator.share({
            title: (this.game && this.game.gameName) || '评论',
            text: (c.content || '').slice(0, 120),
            url
          })
        } else if (navigator.clipboard && navigator.clipboard.writeText) {
          await navigator.clipboard.writeText(url)
          this.$message.success('链接已复制')
        } else {
          this.$message.info(url)
        }
      } catch (e) {
        if (e && e.name !== 'AbortError') {
          this.$message.warning('分享失败')
        }
      }
    },
    async loadComments(opts = { reset: true }) {
      const id = this.$route.params.id
      const nextPage = opts.reset ? 1 : this.commentPage + 1
      this.commentsLoading = true
      try {
        const res = await apiGameComments(id, { page: nextPage, pageSize: this.commentPageSize })
        if (res.code !== 0) return
        const raw = res.data
        // 兼容旧接口：data 直接为评论数组；新接口：{ list, totalRoots, page, pageSize }
        let list = []
        let totalRoots = 0
        let pageNum = nextPage
        if (Array.isArray(raw)) {
          list = raw
          totalRoots = raw.filter(c => !this.normParentId(c) || Number(this.normParentId(c)) === 0).length
          pageNum = 1
        } else if (raw && typeof raw === 'object') {
          list = raw.list || []
          totalRoots = Number(raw.totalRoots) || 0
          pageNum = Number(raw.page) || nextPage
        }
        this.commentTotalRoots = totalRoots
        this.commentPage = pageNum
        const map = {}
        if (!opts.reset) {
          this.comments.forEach(c => {
            map[c.id] = { ...c }
          })
        }
        list.forEach(c => {
          const row = this.normalizeCommentRow(c)
          map[row.id] = row
        })
        this.comments = Object.values(map)
        this.buildCommentTree()
      } finally {
        this.commentsLoading = false
      }
    },
    async loadMoreComments() {
      if (this.commentsLoading || !this.hasMoreCommentRoots) return
      await this.loadComments({ reset: false })
    },
    async collapseComments() {
      if (this.commentsLoading) return
      await this.loadComments({ reset: true })
    },
    normParentId(c) {
      if (!c || typeof c !== 'object') return null
      const v = c.parentId != null ? c.parentId : c.parent_id
      return v
    },
    /** 兼容下划线字段名 */
    normalizeCommentRow(c) {
      if (!c || typeof c !== 'object') return c
      return {
        ...c,
        id: c.id,
        parentId: c.parentId != null ? c.parentId : c.parent_id,
        replyToUserId: c.replyToUserId != null ? c.replyToUserId : c.reply_to_user_id,
        userId: c.userId != null ? c.userId : c.user_id,
        likeCount: c.likeCount != null ? c.likeCount : c.like_count,
        avatarUrl: c.avatarUrl != null ? c.avatarUrl : c.avatar_url,
        createdAt: c.createdAt != null ? c.createdAt : c.created_at,
        replyToNickname: c.replyToNickname != null ? c.replyToNickname : c.reply_to_nickname,
        replyToUsername: c.replyToUsername != null ? c.replyToUsername : c.reply_to_username
      }
    },
    buildCommentTree() {
      const map = {}
      this.comments.forEach(raw => {
        const c = this.normalizeCommentRow(raw)
        c.children = []
        map[c.id] = c
      })
      this.comments = Object.values(map)
      this.comments.forEach(c => {
        const pid = this.normParentId(c)
        if (pid && Number(pid) > 0 && map[pid]) {
          map[pid].children.push(c)
        }
      })
    },
    imgSrc(url) {
      const u = url ? String(url) : ''
      if (!u) return ''
      if (/^https?:\/\//i.test(u)) return u
      const filename = u.split('/').pop()
      return `http://localhost:8080/api/uploads/covers/${filename}`
    },
    avatarSrc(url) {
      const u = url ? String(url) : ''
      if (!u) return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      if (/^https?:\/\//i.test(u)) return u
      const filename = u.split('/').pop()
      return `http://localhost:8080/api/uploads/avatars/${filename}`
    },
    searchByTags() {
      if (!this.game || !this.game.tags) return
      const tagIds = this.game.tags.map(t => t.id).slice(0, 6)
      this.$router.push({ path: '/games', query: { tagIds: tagIds.join(',') } })
    },
    goWeb() {
      if (this.game && this.game.webUrl) {
        window.open(this.game.webUrl, '_blank')
      } else {
        this.$message.info('暂无安装链接')
      }
    },
    async toggleLike() {
      if (!getToken()) return this.$message.warning('请先登录')
      const res = await apiToggleGameLike(this.game.id)
      if (res.code === 0) {
        this.game.liked = res.data.active
        this.game.likeCount = res.data.total
      }
    },
    async toggleFavorite() {
      if (!getToken()) return this.$message.warning('请先登录')
      const res = await apiToggleGameFavorite(this.game.id)
      if (res.code === 0) {
        this.game.favorited = res.data.active
        this.game.favoriteCount = res.data.total
      }
    },
    async rateGame(v) {
      if (!getToken()) return this.$message.warning('请先登录')
      const res = await apiRateGame(this.game.id, Number(v))
      if (res.code === 0) {
        this.game.myRating = res.data.myRating
        this.game.avgRating = res.data.avgRating
      }
    },
    async submitComment() {
      if (!getToken()) return this.$message.warning('请先登录')
      if (!this.newComment || !this.newComment.trim()) return this.$message.warning('请输入评论内容')
      const res = await apiCreateGameComment(this.game.id, {
        content: this.newComment.trim(),
        parentCommentId: 0,
        replyToUserId: null
      })
      if (res.code === 0) {
        this.$message.success('评论成功')
        this.newComment = ''
        await this.loadComments({ reset: true })
        const detailRes = await apiGameDetail(this.game.id)
        if (detailRes.code === 0 && detailRes.data) {
          this.game.commentCount = detailRes.data.commentCount
        }
      }
    },
    toggleReplyBox(commentId) {
      this.$set(this.showReplyBoxMap, commentId, !this.showReplyBoxMap[commentId])
      if (this.showReplyBoxMap[commentId]) {
        this.$set(this.replyTargetMap, commentId, null)
        this.$set(this.replyPlaceholderMap, commentId, '输入回复内容...')
      }
    },
    openReplyTo(parentId, replyToComment) {
      this.$set(this.showReplyBoxMap, parentId, true)
      this.$set(this.replyTargetMap, parentId, replyToComment || null)
      const name = replyToComment ? (replyToComment.nickname || replyToComment.username || '用户') : ''
      this.$set(this.replyPlaceholderMap, parentId, name ? `回复 ${name}...` : '输入回复内容...')
    },
    isReplyExpanded(commentId) {
      return !!this.replyExpandMap[commentId]
    },
    toggleReplyExpand(commentId) {
      this.$set(this.replyExpandMap, commentId, !this.replyExpandMap[commentId])
    },
    visibleReplies(comment) {
      const list = comment && Array.isArray(comment.children) ? comment.children : []
      if (this.isReplyExpanded(comment.id)) return list
      return list.slice(0, this.defaultReplyVisible)
    },
    isMine(comment) {
      return !!(this.currentUserId && comment && Number(comment.userId) === Number(this.currentUserId))
    },
    async deleteComment(comment) {
      if (!this.isMine(comment)) return this.$message.warning('只能删除自己的评论')
      try {
        await this.$confirm('确定删除这条评论吗？删除后无法恢复', '提示', { type: 'warning' })
      } catch (e) {
        return
      }
      const res = await apiDeleteGameComment(this.game.id, comment.id)
      if (res.code === 0) {
        this.$message.success('删除成功')
        await this.loadComments({ reset: true })
        const detailRes = await apiGameDetail(this.game.id)
        if (detailRes.code === 0 && detailRes.data) {
          this.game.commentCount = detailRes.data.commentCount
        }
      } else {
        this.$message.error(res.msg || '删除失败')
      }
    },
    async submitReply(parentComment, replyToComment) {
      if (!getToken()) return this.$message.warning('请先登录')
      const parentId = parentComment.id
      const text = (this.replyTextMap[parentId] || '').trim()
      if (!text) return this.$message.warning('请输入回复内容')
      const res = await apiCreateGameComment(this.game.id, {
        content: text,
        parentCommentId: parentId,
        replyToUserId: replyToComment ? replyToComment.userId : parentComment.userId
      })
      if (res.code === 0) {
        this.$message.success('回复成功')
        this.$set(this.replyTextMap, parentId, '')
        this.$set(this.showReplyBoxMap, parentId, false)
        this.$set(this.replyTargetMap, parentId, null)
        this.$set(this.replyPlaceholderMap, parentId, '输入回复内容...')
        await this.loadComments({ reset: true })
        const detailRes = await apiGameDetail(this.game.id)
        if (detailRes.code === 0 && detailRes.data) {
          this.game.commentCount = detailRes.data.commentCount
        }
      }
    },
    async toggleCommentLike(comment) {
      if (!getToken()) return this.$message.warning('请先登录')
      const res = await apiToggleGameCommentLike(this.game.id, comment.id)
      if (res.code === 0) {
        comment.liked = res.data.active
        comment.likeCount = res.data.total
      }
    }
  }
}
</script>

<style scoped>
/* 深蓝 → 黄灰：整卡、分区、评论模块统一渐变体系 */
.wrap {
  padding: 16px;
  background: transparent;
  border-radius: 14px;
  --d-cream: #ebe6dc;
  --d-muted: #a39a8a;
  --d-warm-line: rgba(210, 198, 175, 0.35);
  --grad-page: linear-gradient(
    168deg,
    rgba(15, 31, 58, 0.97) 0%,
    rgba(26, 45, 74, 0.95) 26%,
    rgba(55, 62, 54, 0.92) 58%,
    rgba(179, 168, 148, 0.9) 100%
  );
  --grad-block: linear-gradient(
    180deg,
    rgba(18, 32, 54, 0.78) 0%,
    rgba(48, 54, 48, 0.72) 52%,
    rgba(130, 120, 102, 0.62) 100%
  );
  --grad-comment-bg: linear-gradient(
    180deg,
    rgba(12, 26, 48, 0.72) 0%,
    rgba(42, 46, 40, 0.65) 48%,
    rgba(108, 100, 86, 0.55) 100%
  );
  --grad-comment-card: linear-gradient(
    155deg,
    rgba(24, 40, 68, 0.9) 0%,
    rgba(52, 56, 50, 0.88) 100%
  );
}
.wrap /deep/ .el-card {
  background: var(--grad-page);
  border: 1px solid var(--d-warm-line);
  box-shadow: 0 18px 48px rgba(6, 12, 24, 0.5);
  color: var(--d-cream);
}
.wrap /deep/ .el-card__body {
  padding: 20px;
}
.panel {
  border-radius: 12px;
}
.top-info {
  display: flex;
  gap: 16px;
  align-items: flex-start;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(255, 248, 233, 0.08);
}
.icon {
  width: 110px;
  height: 110px;
  object-fit: cover;
  border-radius: 18px;
  background: rgba(8, 16, 32, 0.6);
  border: 1px solid var(--d-warm-line);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.25);
}
.meta {
  flex: 1;
}
.title {
  margin: 0;
  font-size: 38px;
  line-height: 1.1;
  color: var(--d-cream);
  text-shadow: 0 2px 12px rgba(0, 0, 0, 0.25);
}
.badges {
  margin-top: 8px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.badge {
  background: rgba(255, 255, 255, 0.07);
  border: 1px solid rgba(200, 188, 165, 0.3);
  color: var(--d-cream);
  border-radius: 6px;
  font-size: 13px;
  padding: 4px 10px;
}
.badge.light {
  color: #dbeafe;
  background: rgba(59, 130, 246, 0.18);
  border-color: rgba(96, 165, 250, 0.4);
}
.stats {
  margin-top: 14px;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}
.stat-item .k {
  color: var(--d-muted);
  font-size: 13px;
}
.stat-item .v {
  margin-top: 4px;
  font-weight: 700;
  font-size: 22px;
  color: var(--d-cream);
}
.actions {
  min-width: 220px;
}
.install-btn {
  width: 100%;
  border-radius: 999px;
  font-size: 18px;
  margin-bottom: 10px;
}
.rate-line {
  margin-top: 10px;
  color: var(--d-muted);
  display: flex;
  align-items: center;
  gap: 6px;
}
.wrap /deep/ .rate-line .el-rate__icon {
  color: rgba(200, 188, 155, 0.45);
}
.wrap /deep/ .rate-line .el-rate__icon.hover {
  transform: scale(1.08);
}
.middle {
  margin-top: 18px;
  padding: 16px 14px 18px;
  border-radius: 12px;
  background: var(--grad-block);
  border: 1px solid rgba(200, 188, 165, 0.22);
  box-shadow:
    inset 0 1px 0 rgba(255, 248, 233, 0.06),
    0 10px 28px rgba(0, 0, 0, 0.2);
}
.tabs {
  display: flex;
  justify-content: center;
  gap: 24px;
  align-items: center;
  margin-bottom: 12px;
}
.tab {
  color: var(--d-muted);
  font-size: 18px;
  cursor: pointer;
  padding: 0 8px 6px;
}
.tab.active {
  color: var(--d-cream);
  font-weight: 700;
  border-bottom: 3px solid rgba(212, 196, 160, 0.85);
}
.detail-img-wrap {
  width: calc((100% - 24px) / 3);
  height: 220px;
  border-radius: 10px;
  overflow: hidden;
  background: rgba(10, 20, 38, 0.85);
  border: 1px solid rgba(200, 188, 165, 0.2);
}
.detail-row {
  width: 100%;
  display: flex;
  gap: 12px;
}
.detail-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.wrap /deep/ .el-carousel__arrow {
  background: rgba(15, 31, 58, 0.65);
  color: var(--d-cream);
}
.wrap /deep/ .el-carousel__arrow:hover {
  background: rgba(30, 47, 73, 0.9);
}
.desc {
  margin-top: 18px;
  padding: 18px 16px 20px;
  border-radius: 12px;
  background: linear-gradient(
    180deg,
    rgba(22, 38, 62, 0.72) 0%,
    rgba(72, 68, 58, 0.62) 48%,
    rgba(168, 156, 136, 0.52) 100%
  );
  border: 1px solid rgba(200, 188, 165, 0.24);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.18);
}
.desc h3 {
  margin: 0 0 12px;
  font-size: 18px;
  font-weight: 700;
  color: var(--d-cream);
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(200, 188, 165, 0.28);
}
.text {
  color: rgba(235, 230, 220, 0.94);
  line-height: 1.85;
}
.web {
  margin-top: 18px;
}
.comment-editor {
  margin-bottom: 16px;
}
.comment-view {
  min-height: 220px;
}
.comment-dark {
  background: var(--grad-comment-bg);
  margin: 10px -6px 0;
  padding: 16px 14px 18px;
  border-radius: 10px;
  border: 1px solid rgba(200, 188, 165, 0.2);
  box-shadow: inset 0 1px 0 rgba(255, 248, 233, 0.04);
}
.comment-editor-dark {
  margin-bottom: 14px;
}
.comment-toolbar-dark {
  margin-bottom: 12px;
}
.comment-toolbar-dark .sort-item {
  color: var(--d-muted);
}
.comment-toolbar-dark .sort-item.active {
  color: var(--d-cream);
}
.comment-list-dark {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.comment-card {
  background: var(--grad-comment-card);
  border: 1px solid rgba(210, 198, 175, 0.28);
  border-radius: 12px;
  padding: 14px 14px 12px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
}
.comment-row {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}
.comment-main {
  flex: 1;
  min-width: 0;
}
.comment-head {
  display: flex;
  align-items: center;
  gap: 8px;
  justify-content: space-between;
}
.meta-line {
  margin-top: 6px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
  font-size: 12px;
  color: var(--d-muted);
}
.meta-line .dot {
  color: rgba(160, 150, 130, 0.55);
}
.meta-line .region {
  color: var(--d-muted);
}
.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid rgba(200, 188, 165, 0.35);
  background: rgba(10, 20, 38, 0.75);
  flex-shrink: 0;
}
.author {
  font-weight: 600;
  color: var(--d-cream);
  font-size: 15px;
}
.reply-author {
  font-size: 14px;
  font-weight: 600;
  color: rgba(235, 230, 220, 0.95);
}
.reply-arrow {
  margin: 0 6px;
  color: rgba(160, 150, 130, 0.75);
  font-size: 10px;
  vertical-align: middle;
}
.comment-toolbar {
  display: flex;
  gap: 16px;
  margin-bottom: 10px;
  align-items: center;
}
.sort-item {
  color: #64748b;
  cursor: pointer;
  padding: 2px 0;
}
.sort-item.active {
  color: var(--d-cream);
  font-weight: 700;
}
.comment-dark .content {
  margin-top: 10px;
  color: rgba(240, 236, 228, 0.96);
  line-height: 1.65;
  font-size: 15px;
  word-break: break-word;
}
.action-bar {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 14px 18px;
  font-size: 13px;
  color: var(--d-muted);
}
.action-bar .act {
  cursor: pointer;
  user-select: none;
}
.action-bar .act:hover {
  color: var(--d-cream);
}
.action-bar .like-act.liked {
  color: #ff6b6b;
}
.action-bar .star-act.starred {
  color: #f5a623;
}
.action-bar .danger-act {
  color: #c45c5c;
}
.reply-actions {
  margin-top: 10px;
}
.reply-list {
  margin-top: 16px;
  padding-left: 8px;
  border-left: 2px solid rgba(200, 188, 165, 0.22);
  margin-left: 4px;
}
.reply-item {
  display: flex;
  gap: 10px;
  padding: 12px 0 12px 8px;
  margin-left: 6px;
}
.reply-item + .reply-item {
  border-top: 1px solid rgba(255, 248, 233, 0.06);
  margin-top: 0;
  padding-top: 14px;
}
.reply-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid rgba(200, 188, 165, 0.3);
  background: rgba(10, 20, 38, 0.7);
  flex-shrink: 0;
}
.reply-main {
  flex: 1;
  min-width: 0;
}
.reply-editor {
  margin-top: 12px;
  padding: 12px;
  background: rgba(8, 18, 36, 0.55);
  border: 1px solid rgba(200, 188, 165, 0.25);
  border-radius: 10px;
}
.reply-toggle {
  margin-top: 8px;
  padding-left: 8px;
}
.reply-toggle .act {
  font-size: 13px;
  color: var(--d-muted);
  cursor: pointer;
}
.reply-toggle .act:hover {
  color: var(--d-cream);
}
.comment-page-footer {
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px solid rgba(200, 188, 165, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  font-size: 14px;
  color: var(--d-muted);
}
.footer-act {
  cursor: pointer;
  user-select: none;
}
.footer-act:hover:not(.disabled) {
  color: var(--d-cream);
}
.footer-act.disabled {
  opacity: 0.45;
  pointer-events: none;
}
.footer-sep {
  color: rgba(160, 150, 130, 0.45);
}
.empty-hint {
  padding: 48px 16px;
}
.comment-dark /deep/ .dark-input .el-textarea__inner {
  background: rgba(8, 18, 36, 0.6);
  border-color: rgba(200, 188, 165, 0.32);
  color: var(--d-cream);
}
.comment-dark /deep/ .dark-input .el-input__count {
  background: transparent;
  color: var(--d-muted);
}
.comment-submit-btn {
  border-radius: 20px;
}
.loading {
  padding: 24px 16px 48px;
  text-align: center;
  color: var(--d-muted);
}
.comment-dark .loading {
  color: var(--d-muted);
}
.wrap .loading {
  color: var(--d-muted);
  padding: 80px 16px;
}
</style>

