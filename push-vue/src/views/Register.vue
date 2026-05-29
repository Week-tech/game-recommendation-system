<template>
  <div class="register-page">
    <div class="register-card">
      <div class="register-left">
        <div class="illustration" aria-hidden="true">
          <svg viewBox="0 0 400 360" xmlns="http://www.w3.org/2000/svg">
            <defs>
              <linearGradient id="regBgArc" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" style="stop-color:#e8e0f5" />
                <stop offset="100%" style="stop-color:#d4e8f7" />
              </linearGradient>
            </defs>
            <ellipse cx="200" cy="120" rx="160" ry="90" fill="url(#regBgArc)" opacity="0.6" />
            <rect x="80" y="200" width="240" height="12" rx="4" fill="#1e3a5f" />
            <rect x="100" y="140" width="200" height="72" rx="6" fill="#2d4a6f" />
            <rect x="175" y="155" width="50" height="36" rx="3" fill="#93c5fd" opacity="0.9" />
            <circle cx="200" cy="210" r="38" fill="#fbbf77" />
            <path d="M175 195 Q200 175 225 195 L220 235 Q200 248 180 235 Z" fill="#60a5fa" />
            <rect x="168" y="232" width="64" height="70" rx="4" fill="#3b82f6" />
            <rect x="120" y="248" width="28" height="40" rx="4" fill="#ea580c" />
            <ellipse cx="134" cy="230" rx="22" ry="18" fill="#22c55e" />
            <rect x="252" y="248" width="28" height="40" rx="4" fill="#ea580c" />
            <ellipse cx="266" cy="230" rx="22" ry="18" fill="#22c55e" />
            <rect x="300" y="100" width="56" height="8" rx="2" fill="#cbd5e1" />
            <circle cx="328" cy="88" r="10" fill="#f59e0b" />
            <rect x="305" y="115" width="18" height="24" rx="1" fill="#64748b" />
            <rect x="328" y="115" width="18" height="24" rx="1" fill="#64748b" />
          </svg>
        </div>
      </div>
      <div class="register-right">
        <h1 class="title">创建你的探索账号</h1>

        <div class="form-block">
          <div class="field-wrap">
            <input
              v-model="form.username"
              class="inp"
              :class="{ 'inp-error': usernameError }"
              type="text"
              autocomplete="username"
              placeholder="请输入账号"
              @blur="onUsernameBlur"
            />
            <p v-show="usernameError" class="field-error">{{ usernameError }}</p>
          </div>

          <div class="field-wrap">
            <input
              v-model="form.password"
              class="inp"
              :class="{ 'inp-error': passwordError }"
              type="password"
              autocomplete="new-password"
              placeholder="请输入密码"
              @blur="onPasswordBlur"
            />
            <p v-show="passwordError" class="field-error">{{ passwordError }}</p>
          </div>

          <div class="field-wrap">
            <input
              v-model="form.nickname"
              class="inp"
              :class="{ 'inp-error': nicknameError }"
              type="text"
              autocomplete="nickname"
              placeholder="昵称（选填，留空将与账号相同）"
              @blur="onNicknameBlur"
            />
            <p v-show="nicknameError" class="field-error">{{ nicknameError }}</p>
          </div>

          <div class="field-wrap tag-field">
            <div class="tag-label">兴趣标签（至少 1 个，最多 6 个）</div>
            <TagSelector v-model="tagIds" :max="6" />
            <p v-show="tagsError" class="field-error">{{ tagsError }}</p>
            <p class="tag-hint">已选择 {{ (tagIds || []).length }} / 6 个</p>
          </div>

          <div class="field-wrap">
            <div class="captcha-row">
              <div class="captcha-inp-wrap">
                <input
                  v-model="captchaInput"
                  class="inp captcha-inp"
                  :class="{ 'inp-error': captchaError }"
                  type="text"
                  maxlength="6"
                  placeholder="请输入验证码"
                  @blur="onCaptchaBlur"
                  @keyup.enter="onSubmit"
                />
                <p v-show="captchaError" class="field-error">{{ captchaError }}</p>
              </div>
              <canvas
                ref="captchaCanvas"
                class="captcha-canvas"
                title="点击刷新验证码"
                role="button"
                tabindex="0"
                @click="refreshCaptcha"
                @keyup.enter="refreshCaptcha"
              />
            </div>
          </div>

          <button type="button" class="btn-primary" :disabled="loading" @click="onSubmit">
            {{ loading ? '提交中…' : '注册并登录' }}
          </button>
          <div class="form-footer">
            <a href="#" class="link-left" @click.prevent="$router.push('/login')">已有账号？去登录</a>
          </div>
        </div>
      </div>
    </div>

    <div class="corner-deco" aria-hidden="true">
      <svg viewBox="0 0 48 48" width="48" height="48" xmlns="http://www.w3.org/2000/svg">
        <rect x="6" y="8" width="36" height="28" rx="6" fill="rgba(255,255,255,0.22)" />
        <path d="M20 22 L24 26 L32 18" fill="none" stroke="rgba(255,255,255,0.85)" stroke-width="2.5" stroke-linecap="round" />
      </svg>
    </div>
  </div>
</template>

<script>
import TagSelector from '../components/TagSelector.vue'
import { apiRegister } from '../api'
import { setAuth } from '../utils/auth'
import { generateCaptchaCode, drawCaptcha, matchCaptcha } from '../utils/captcha'

const USERNAME_RE = /^[a-zA-Z0-9_]{3,20}$/
const PASSWORD_RE = /^[\x21-\x7E]{3,20}$/

export default {
  name: 'Register',
  components: { TagSelector },
  data() {
    return {
      loading: false,
      form: {
        username: '',
        password: '',
        nickname: ''
      },
      tagIds: [],
      captchaInput: '',
      captchaCode: '',
      usernameBlurred: false,
      passwordBlurred: false,
      nicknameBlurred: false,
      captchaBlurred: false,
      tagsTouched: false
    }
  },
  computed: {
    usernameError() {
      if (!this.usernameBlurred) return ''
      const v = (this.form.username || '').trim()
      if (!v) return '账号不能为空'
      if (!USERNAME_RE.test(v)) {
        return '账号长度需为 3～20 位，仅支持字母、数字、下划线'
      }
      return ''
    },
    passwordError() {
      if (!this.passwordBlurred) return ''
      const v = this.form.password || ''
      if (!v) return '密码不能为空'
      if (!PASSWORD_RE.test(v)) {
        return '密码长度需为 3～20 位，支持字母、数字、下划线及常见特殊符号（不可含空格）'
      }
      return ''
    },
    nicknameError() {
      if (!this.nicknameBlurred) return ''
      const v = (this.form.nickname || '').trim()
      if (!v) return ''
      if (v.length > 32) return '昵称最长 32 个字符'
      return ''
    },
    captchaError() {
      if (!this.captchaBlurred) return ''
      const v = (this.captchaInput || '').trim()
      if (!v) return '验证码不能为空'
      return ''
    },
    tagsError() {
      if (!this.tagsTouched) return ''
      if (!this.tagIds || this.tagIds.length < 1) return '请至少选择 1 个兴趣标签'
      return ''
    }
  },
  mounted() {
    this.$nextTick(() => this.refreshCaptcha())
  },
  methods: {
    refreshCaptcha() {
      this.captchaCode = generateCaptchaCode(4)
      this.captchaInput = ''
      this.$nextTick(() => {
        const el = this.$refs.captchaCanvas
        if (el) drawCaptcha(el, this.captchaCode, { width: 112, height: 40 })
      })
    },
    onUsernameBlur() {
      this.usernameBlurred = true
    },
    onPasswordBlur() {
      this.passwordBlurred = true
    },
    onNicknameBlur() {
      this.nicknameBlurred = true
    },
    onCaptchaBlur() {
      this.captchaBlurred = true
    },
    validateAll() {
      this.usernameBlurred = true
      this.passwordBlurred = true
      this.nicknameBlurred = true
      this.captchaBlurred = true
      this.tagsTouched = true
      return (
        !this.usernameError &&
        !this.passwordError &&
        !this.nicknameError &&
        !this.captchaError &&
        !this.tagsError
      )
    },
    async onSubmit() {
      if (!this.validateAll()) return

      const u = (this.form.username || '').trim()
      if (!USERNAME_RE.test(u) || !PASSWORD_RE.test(this.form.password)) {
        this.$message.warning('请修正账号或密码格式')
        return
      }
      if (!matchCaptcha(this.captchaInput, this.captchaCode)) {
        this.$message.error('验证码错误')
        this.refreshCaptcha()
        return
      }

      let nickname = (this.form.nickname || '').trim()
      if (!nickname) nickname = u

      this.loading = true
      try {
        const payload = {
          username: u,
          password: this.form.password,
          nickname,
          tagIds: (this.tagIds || []).map(Number)
        }
        const res = await apiRegister(payload)
        if (res.code !== 0) {
          this.$message.error(res.msg || '注册失败')
          this.refreshCaptcha()
          return
        }
        const auth = res.data
        setAuth(auth.token, auth.role)
        this.$message.success('注册成功')
        this.$router.push('/home')
      } catch (e) {
        let msg = (e && e.message) || '注册失败'
        if (e && e.response && e.response.data) {
          const data = e.response.data
          msg = data.msg || data.message || msg
        }
        this.$message.error(msg)
        this.refreshCaptcha()
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
/* 与首页 FrontLayout 相同的纵向渐变背景 */
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  box-sizing: border-box;
  position: relative;
  /* 蓝灰 → 绿青，自上而下 */
  background: linear-gradient(180deg, #3d4f5c 0%, #2d6b6b 45%, #0d9488 100%);
}

.register-card {
  display: flex;
  width: 100%;
  max-width: 960px;
  min-height: 480px;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.28);
}

.register-left {
  flex: 0 0 42%;
  min-width: 0;
  background: linear-gradient(165deg, #f8fafc 0%, #eef2ff 50%, #e0f2fe 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px 24px;
}

.illustration {
  width: 90%;
  max-width: 324px; /* 原 360px 缩小十分之一 */
}
.illustration svg {
  width: 100%;
  height: auto;
  display: block;
}

.register-right {
  flex: 1;
  min-width: 0;
  padding: 40px 40px 36px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  overflow-y: auto;
  max-height: 100vh;
}

.title {
  margin: 0 0 24px;
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
  text-align: center;
  letter-spacing: 0.5px;
}

.form-block {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.field-wrap {
  margin-bottom: 10px;
}

.tag-field {
  margin-bottom: 12px;
}

.tag-label {
  font-size: 13px;
  color: #475569;
  margin-bottom: 8px;
  font-weight: 600;
}

.tag-hint {
  margin: 8px 0 0;
  font-size: 12px;
  color: #64748b;
}

.field-error {
  margin: 6px 0 0;
  padding: 0 2px;
  font-size: 12px;
  line-height: 1.4;
  color: #dc2626;
}

.inp {
  width: 100%;
  height: 44px;
  padding: 0 14px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  color: #334155;
  background: #fff;
  outline: none;
  box-sizing: border-box;
  transition: border-color 0.2s;
}
.inp::placeholder {
  color: #94a3b8;
}
.inp:focus {
  border-color: #14b8a6;
}
.inp.inp-error {
  border-color: #f87171;
}

.captcha-row {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.captcha-inp-wrap {
  flex: 1;
  min-width: 0;
}

.captcha-canvas {
  flex-shrink: 0;
  width: 112px;
  height: 40px;
  margin-top: 2px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  cursor: pointer;
  vertical-align: middle;
  background: #f8fafc;
}

.btn-primary {
  width: 100%;
  height: 46px;
  margin-top: 10px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  background: #0d9488;
  cursor: pointer;
  transition: background 0.2s, transform 0.1s;
}
.btn-primary:hover:not(:disabled) {
  background: #0f766e;
}
.btn-primary:active:not(:disabled) {
  transform: scale(0.99);
}
.btn-primary:disabled {
  opacity: 0.75;
  cursor: not-allowed;
}

.form-footer {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 18px;
  font-size: 13px;
}

.link-left {
  color: #0d9488;
  text-decoration: none;
  font-weight: 600;
}
.link-left:hover {
  text-decoration: underline;
}

.corner-deco {
  position: fixed;
  right: 28px;
  bottom: 28px;
  pointer-events: none;
  opacity: 0.95;
}

/* TagSelector 在白色表单内的样式 */
.register-right /deep/ .tag-selector {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px 10px;
}
.register-right /deep/ .el-checkbox {
  margin-right: 0;
}
.register-right /deep/ .el-checkbox__label {
  display: inline-block;
  padding: 6px 10px;
  border-radius: 8px;
  border: 1px solid #cbd5e1;
  background: #f8fafc;
  color: #334155;
  font-size: 13px;
}
.register-right /deep/ .el-checkbox__input.is-checked + .el-checkbox__label {
  background: linear-gradient(90deg, #0d9488 0%, #0ea5e9 100%);
  color: #fff;
  border-color: transparent;
}
.register-right /deep/ .hint {
  display: none;
}

@media (max-width: 900px) {
  .register-card {
    flex-direction: column;
    max-width: 480px;
  }
  .register-left {
    flex: none;
    max-height: 200px;
    padding: 20px;
  }
  .illustration {
    max-width: 180px; /* 原 200px 缩小十分之一 */
  }
  .register-right {
    padding: 28px 22px 32px;
  }
}
</style>
