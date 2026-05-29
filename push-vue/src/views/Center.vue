<template>
  <div class="wrap">
    <div class="page-title">个人中心</div>

    <section class="panel">
      <div class="panel-title">基本信息</div>
      <div class="row">
        <div class="avatar-box">
          <img :src="avatarUrl" class="avatar" />
          <el-upload
            class="upload"
            action="/api/users/me/avatar"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="onAvatarSuccess"
            :before-upload="beforeAvatarUpload"
          >
            <el-button size="small" class="game-btn">上传头像</el-button>
          </el-upload>
        </div>

        <div class="info">
          <div class="item">
            <div class="label">用户名</div>
            <div class="value readonly">{{ profile.username }}</div>
          </div>
          <div class="item">
            <div class="label">角色</div>
            <div class="value readonly">{{ profile.role }}</div>
          </div>
          <div class="item">
            <div class="label">昵称</div>
            <div class="value edit-line">
              <el-input v-model="nickname" size="small" class="input-main" />
              <el-button size="small" class="game-btn" :disabled="!nicknameChanged" @click="saveNickname">
                保存昵称
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="panel panel-combined">
      <div class="sub-tabs">
        <button
          type="button"
          class="sub-tab"
          :class="{ active: centerSubTab === 'password' }"
          @click="centerSubTab = 'password'"
        >
          修改密码
        </button>
        <button
          type="button"
          class="sub-tab"
          :class="{ active: centerSubTab === 'tags' }"
          @click="centerSubTab = 'tags'"
        >
          兴趣标签
        </button>
        <button
          type="button"
          class="sub-tab"
          :class="{ active: centerSubTab === 'favorites' }"
          @click="centerSubTab = 'favorites'"
        >
          我的收藏
        </button>
      </div>

      <div v-show="centerSubTab === 'password'" class="tab-pane">
        <el-form :model="pwdForm" label-width="100px" class="pwd-form">
          <el-form-item label="旧密码">
            <el-input v-model="pwdForm.oldPassword" type="password" show-password class="input-main" />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input v-model="pwdForm.newPassword" type="password" show-password class="input-main" />
          </el-form-item>
          <el-form-item label="确认新密码">
            <el-input v-model="pwdForm.confirmPassword" type="password" show-password class="input-main" />
          </el-form-item>
        </el-form>
        <div class="pwd-error" v-if="pwdForm.confirmPassword && !passwordConfirmed">两次输入的新密码不一致</div>
        <el-button class="game-btn tab-action" :disabled="!canSavePassword" @click="savePassword">保存密码</el-button>
      </div>

      <div v-show="centerSubTab === 'tags'" class="tab-pane">
        <div class="tag-tip">已选 {{ (tagIds || []).length }}/6 个</div>
        <TagSelector v-model="tagIds" :max="6" />
        <el-button class="game-btn tab-action" :disabled="!tagsChanged" @click="saveTags">保存兴趣标签</el-button>
      </div>

      <div v-show="centerSubTab === 'favorites'" class="tab-pane">
        <div class="favorite-grid">
          <GameCard v-for="g in favorites" :key="g.id" :game="g" variant="home-hero-compact" />
        </div>
        <div v-if="favorites.length === 0" class="empty-tip">你还没有收藏游戏，去游戏详情页点「收藏」试试。</div>
      </div>
    </section>
  </div>
</template>

<script>
import TagSelector from '../components/TagSelector.vue'
import GameCard from '../components/GameCard.vue'
import { apiChangePassword, apiMe, apiMyFavorites, apiUpdateTags } from '../api'
import { getToken } from '../utils/auth'
import axios from '../utils/axios'

export default {
  name: 'Center',
  components: { TagSelector, GameCard },
  data() {
    return {
      centerSubTab: 'password',
      profile: {},
      nickname: '',
      originalNickname: '',
      tagIds: [],
      originalTagIds: [],
      favorites: [],
      pwdForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
    }
  },
  computed: {
    avatarUrl() {
      if (this.profile && this.profile.avatarPath) {
        const ap = this.profile.avatarPath || ''
        const filename = String(ap).split('/').pop()
        return `http://localhost:8080/api/uploads/avatars/${filename}`
      }
      return 'https://dummyimage.com/180x180/409eff/ffffff.png&text=U'
    },
    uploadHeaders() {
      const token = getToken()
      return token ? { Authorization: `Bearer ${token}` } : {}
    },
    nicknameChanged() {
      return (this.nickname || '').trim() !== (this.originalNickname || '').trim()
    },
    tagsChanged() {
      const a = (this.tagIds || []).map(Number).sort((x, y) => x - y).join(',')
      const b = (this.originalTagIds || []).map(Number).sort((x, y) => x - y).join(',')
      return a !== b
    },
    passwordConfirmed() {
      return this.pwdForm.newPassword === this.pwdForm.confirmPassword
    },
    canSavePassword() {
      return !!this.pwdForm.oldPassword && !!this.pwdForm.newPassword && !!this.pwdForm.confirmPassword && this.passwordConfirmed
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      const res = await apiMe()
      if (res.code === 0) {
        this.profile = res.data || {}
        this.nickname = this.profile.nickname || ''
        this.originalNickname = this.nickname
        this.tagIds = (this.profile.tags || []).map(t => t.id)
        this.originalTagIds = [...this.tagIds]
      } else {
        this.$message.error(res.msg || '加载失败')
      }
      const favRes = await apiMyFavorites({ limit: 100 })
      if (favRes.code === 0) this.favorites = favRes.data || []
    },
    async saveTags() {
      const payload = { tagIds: this.tagIds }
      const res = await apiUpdateTags(payload)
      if (res.code === 0) {
        this.$message.success('保存成功')
        await this.load()
      } else {
        this.$message.error(res.msg || '保存失败')
      }
    },
    async savePassword() {
      if (!this.passwordConfirmed) {
        this.$message.warning('两次新密码不一致')
        return
      }
      const payload = { oldPassword: this.pwdForm.oldPassword, newPassword: this.pwdForm.newPassword }
      const res = await apiChangePassword(payload)
      if (res.code === 0) {
        this.$message.success('密码已修改')
        this.pwdForm.oldPassword = ''
        this.pwdForm.newPassword = ''
        this.pwdForm.confirmPassword = ''
      } else {
        this.$message.error(res.msg || '修改失败')
      }
    },
    async saveNickname() {
      const res = await axios.put('/api/users/me/nickname', { nickname: this.nickname })
      if (res.data && res.data.code === 0) {
        this.$message.success('昵称已更新')
        await this.load()
      } else {
        this.$message.error(res.data.msg || '更新失败')
      }
    },
    beforeAvatarUpload(file) {
      const isImage = file.type.startsWith('image/')
      if (!isImage) this.$message.error('请选择图片文件')
      return isImage
    },
    async onAvatarSuccess() {
      this.$message.success('头像上传成功')
      await this.load()
    }
  }
}
</script>

<style scoped>
/* 与游戏详情页统一的深蓝 → 黄灰主题 */
.wrap {
  padding: 16px;
  background: transparent;
  border-radius: 14px;
  --d-cream: #ebe6dc;
  --d-muted: #a39a8a;
  --d-warm-line: rgba(210, 198, 175, 0.35);
  --grad-block: linear-gradient(
    180deg,
    rgba(18, 32, 54, 0.78) 0%,
    rgba(48, 54, 48, 0.72) 52%,
    rgba(130, 120, 102, 0.62) 100%
  );
}
.page-title {
  font-size: 26px;
  font-weight: 700;
  color: var(--d-cream);
  margin: 4px 2px 18px;
  text-shadow: 0 2px 12px rgba(0, 0, 0, 0.25);
}
.panel {
  background: var(--grad-block);
  border: 1px solid rgba(200, 188, 165, 0.22);
  border-radius: 14px;
  box-shadow:
    inset 0 1px 0 rgba(255, 248, 233, 0.06),
    0 16px 40px rgba(6, 12, 24, 0.35);
  padding: 18px;
  margin-bottom: 24px;
  color: var(--d-cream);
}
.panel-title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 14px;
  color: var(--d-cream);
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(200, 188, 175, 0.25);
}
.panel-combined .sub-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 20px;
  align-items: center;
  justify-content: flex-start;
  padding-bottom: 4px;
  margin-bottom: 4px;
  border-bottom: 1px solid rgba(200, 188, 175, 0.22);
}
.sub-tab {
  margin: 0;
  padding: 8px 4px 12px;
  font-size: 16px;
  font-weight: 600;
  color: var(--d-muted);
  background: none;
  border: none;
  border-bottom: 3px solid transparent;
  cursor: pointer;
  font-family: inherit;
  transition: color 0.15s ease, border-color 0.15s ease;
}
.sub-tab:hover {
  color: rgba(235, 230, 220, 0.88);
}
.sub-tab.active {
  color: var(--d-cream);
  border-bottom-color: rgba(212, 196, 160, 0.9);
}
.tab-pane {
  padding-top: 16px;
  min-height: 120px;
}
.tab-action {
  margin-top: 16px;
}
.row {
  display: flex;
  gap: 20px;
}
.avatar-box {
  width: 210px;
}
.avatar {
  width: 180px;
  height: 180px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid rgba(96, 165, 250, 0.65);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3);
}
.upload {
  margin-top: 12px;
}
.info {
  flex: 1;
}
.item {
  display: flex;
  align-items: center;
  margin-bottom: 14px;
  gap: 12px;
}
.label {
  width: 70px;
  color: var(--d-muted);
}
.value {
  flex: 1;
  color: rgba(235, 230, 220, 0.95);
}
.readonly {
  color: var(--d-muted);
}
.edit-line {
  display: flex;
  align-items: center;
  gap: 10px;
}
.input-main {
  max-width: 300px;
}
.tag-tip {
  font-size: 12px;
  color: var(--d-muted);
  margin-bottom: 10px;
}
.pwd-form {
  max-width: 520px;
}
.pwd-error {
  color: #f87171;
  font-size: 12px;
  margin: 4px 0 10px 100px;
}
.game-btn {
  border: none !important;
  border-radius: 8px;
  color: #fff !important;
  background: linear-gradient(90deg, #3b82f6 0%, #06b6d4 100%) !important;
  box-shadow: 0 8px 18px rgba(31, 91, 191, 0.26);
  transition: transform 0.18s ease, box-shadow 0.18s ease, filter 0.18s ease;
}
.game-btn:hover {
  transform: translateY(-1px);
  filter: brightness(1.03);
  box-shadow: 0 10px 22px rgba(25, 76, 160, 0.32);
}
.game-btn.is-disabled,
.game-btn.is-disabled:hover {
  background: rgba(80, 88, 96, 0.65) !important;
  box-shadow: none;
  transform: none;
  color: rgba(235, 230, 220, 0.45) !important;
}
.panel /deep/ .el-input__inner {
  border-radius: 8px;
  padding-left: 12px;
  padding-right: 12px;
  background: rgba(8, 18, 36, 0.55);
  border-color: rgba(200, 188, 165, 0.32);
  color: var(--d-cream);
}
.panel /deep/ .el-input__inner::placeholder {
  color: var(--d-muted);
}
.panel /deep/ .el-input__inner:focus {
  border-color: rgba(96, 165, 250, 0.75);
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.2);
}
.panel /deep/ .el-form-item__label {
  color: var(--d-muted);
}
.panel /deep/ .tag-selector {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px 12px;
}
.panel /deep/ .el-checkbox {
  margin-right: 0;
}
.panel /deep/ .el-checkbox__label {
  display: inline-block;
  padding: 6px 10px;
  border-radius: 8px;
  border: 1px solid rgba(200, 188, 165, 0.28);
  background: rgba(255, 255, 255, 0.06);
  color: var(--d-cream);
}
.panel /deep/ .el-checkbox__input.is-checked + .el-checkbox__label {
  background: linear-gradient(90deg, rgba(59, 130, 246, 0.9) 0%, rgba(6, 182, 212, 0.8) 100%);
  color: #fff;
  border-color: transparent;
}
/* 收藏为缩小版 hero 卡片，自动多列排布 */
.favorite-grid {
  margin-top: 8px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(96px, 1fr));
  justify-items: center;
  column-gap: 12px;
  row-gap: 14px;
  margin-bottom: 8px;
}
.empty-tip {
  color: var(--d-muted);
  font-size: 13px;
}
</style>

