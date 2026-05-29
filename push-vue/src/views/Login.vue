<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-left">
        <div class="illustration" aria-hidden="true">
          <svg viewBox="0 0 400 360" xmlns="http://www.w3.org/2000/svg">
            <defs>
              <linearGradient id="bgArc" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" style="stop-color:#e8e0f5" />
                <stop offset="100%" style="stop-color:#d4e8f7" />
              </linearGradient>
            </defs>
            <ellipse cx="200" cy="120" rx="160" ry="90" fill="url(#bgArc)" opacity="0.6" />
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
      <div class="login-right">
        <h1 class="title">探索属于你的游戏</h1>

        <div v-if="isLocked" class="lock-banner">
          登录已锁定，请 {{ lockCountdownText }} 后再试（连续错误 6 次，锁定 2 分钟）
        </div>

        <div class="form-block">
          <div class="field-wrap">
            <input
              v-model="form.username"
              class="inp"
              :class="{ 'inp-error': usernameError }"
              type="text"
              autocomplete="username"
              placeholder="请输入账号"
              :disabled="isLocked"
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
              autocomplete="current-password"
              placeholder="请输入密码"
              :disabled="isLocked"
              @blur="onPasswordBlur"
              @keyup.enter="onSubmit"
            />
            <p v-show="passwordError" class="field-error">{{ passwordError }}</p>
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
                  :disabled="isLocked"
                  @blur="onCaptchaBlur"
                  @keyup.enter="onSubmit"
                />
                <p v-show="captchaError" class="field-error">{{ captchaError }}</p>
              </div>
              <canvas
                ref="captchaCanvas"
                class="captcha-canvas"
                :class="{ 'is-disabled': isLocked }"
                title="点击刷新验证码"
                role="button"
                tabindex="0"
                @click="!isLocked && refreshCaptcha()"
                @keyup.enter="!isLocked && refreshCaptcha()"
              />
            </div>
          </div>

          <button type="button" class="btn-login" :disabled="loading || isLocked" @click="onSubmit">
            {{ loading ? '登录中…' : isLocked ? '已锁定' : '登录' }}
          </button>
          <div class="login-footer">
            <a href="#" class="link-left" @click.prevent="$router.push('/register')">还没有账号？请注册</a>
            <a href="#" class="link-right" @click.prevent="onForgot">忘记密码</a>
          </div>
        </div>
      </div>
    </div>

    <div class="corner-deco" aria-hidden="true">
      <svg viewBox="0 0 48 48" width="48" height="48" xmlns="http://www.w3.org/2000/svg">
        <rect x="6" y="8" width="36" height="28" rx="6" fill="rgba(255,255,255,0.35)" />
        <path d="M20 22 L24 26 L32 18" fill="none" stroke="rgba(255,255,255,0.9)" stroke-width="2.5" stroke-linecap="round" />
      </svg>
    </div>
  </div>
</template>

<script>
import { apiLogin } from '../api'
import { setAuth } from '../utils/auth'
import { generateCaptchaCode, drawCaptcha, matchCaptcha } from '../utils/captcha'
import { getLockState, recordLoginFailure, clearLoginFailures } from '../utils/loginLockout'

/** 账号：3～20 位，字母 / 数字 / 下划线 */
const USERNAME_RE = /^[a-zA-Z0-9_]{3,20}$/

/** 密码：3～20 位，可打印 ASCII（字母、数字、常见特殊符号，不含空格） */
const PASSWORD_RE = /^[\x21-\x7E]{3,20}$/

export default {
  name: 'Login',
  data() {
    return {
      form: {
        username: '',
        password: ''
      },
      captchaInput: '',
      captchaCode: '',
      loading: false,
      usernameBlurred: false,
      passwordBlurred: false,
      captchaBlurred: false,
      lockRemainingSec: 0,
      lockTimer: null
    }
  },
  computed: {
    isLocked() {
      return this.lockRemainingSec > 0
    },
    lockCountdownText() {
      const s = this.lockRemainingSec
      const m = Math.floor(s / 60)
      const r = s % 60
      return `${String(m).padStart(2, '0')}:${String(r).padStart(2, '0')}`
    },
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
    captchaError() {
      if (!this.captchaBlurred) return ''
      const v = (this.captchaInput || '').trim()
      if (!v) return '验证码不能为空'
      return ''
    }
  },
  mounted() {
    this.syncLockFromStorage()
    this.$nextTick(() => this.refreshCaptcha())
  },
  beforeDestroy() {
    this.stopLockTimer()
  },
  methods: {
    syncLockFromStorage() {
      const s = getLockState()
      if (s.locked) {
        this.lockRemainingSec = Math.ceil(s.remainingMs / 1000)
        this.startLockTimer()
      } else {
        this.lockRemainingSec = 0
        this.stopLockTimer()
      }
    },
    startLockTimer() {
      this.stopLockTimer()
      this.lockTimer = setInterval(() => {
        const s = getLockState()
        if (!s.locked) {
          this.lockRemainingSec = 0
          this.stopLockTimer()
          return
        }
        this.lockRemainingSec = Math.ceil(s.remainingMs / 1000)
      }, 1000)
    },
    stopLockTimer() {
      if (this.lockTimer) {
        clearInterval(this.lockTimer)
        this.lockTimer = null
      }
    },
    onUsernameBlur() {
      this.usernameBlurred = true
    },
    onPasswordBlur() {
      this.passwordBlurred = true
    },
    onCaptchaBlur() {
      this.captchaBlurred = true
    },
    refreshCaptcha() {
      if (this.isLocked) return
      this.captchaCode = generateCaptchaCode(4)
      this.captchaInput = ''
      this.$nextTick(() => {
        const el = this.$refs.captchaCanvas
        if (el) drawCaptcha(el, this.captchaCode, { width: 112, height: 40 })
      })
    },
    onForgot() {
      this.$router.push('/forgot-password')
    },
    validateAllFields() {
      this.usernameBlurred = true
      this.passwordBlurred = true
      this.captchaBlurred = true
      return !this.usernameError && !this.passwordError && !this.captchaError
    },
    async onSubmit() {
      if (this.isLocked) {
        this.$message.warning(`请等待 ${this.lockCountdownText} 后再试`)
        return
      }

      if (!this.validateAllFields()) {
        return
      }

      const u = (this.form.username || '').trim()
      if (!USERNAME_RE.test(u)) {
        this.$message.warning('请修正账号格式')
        return
      }
      if (!PASSWORD_RE.test(this.form.password)) {
        this.$message.warning('请修正密码格式')
        return
      }
      if (!matchCaptcha(this.captchaInput, this.captchaCode)) {
        this.$message.error('验证码错误')
        const r = recordLoginFailure()
        if (r.locked) {
          this.syncLockFromStorage()
          this.$message.error('连续错误次数过多，已锁定 2 分钟')
        }
        this.refreshCaptcha()
        return
      }

      this.loading = true
      try {
        const res = await apiLogin({
          username: u,
          password: this.form.password
        })
        if (res.code !== 0) {
          const r = recordLoginFailure()
          if (r.locked) {
            this.syncLockFromStorage()
            this.$message.error('您的账号或密码错误，连续错误次数过多，已锁定 2 分钟')
          } else {
            this.$message.error('您的账号或密码错误')
          }
          this.refreshCaptcha()
          return
        }
        clearLoginFailures()
        this.stopLockTimer()
        this.lockRemainingSec = 0
        const auth = res.data
        setAuth(auth.token, auth.role)
        this.$message.success('登录成功')
        this.$router.push('/home')
      } catch (e) {
        const r = recordLoginFailure()
        if (r.locked) {
          this.syncLockFromStorage()
          this.$message.error('您的账号或密码错误，连续错误次数过多，已锁定 2 分钟')
        } else {
          // 网络断开、5xx 等（正常账号密码错误应走 res.code !== 0，不再进此处）
          this.$message.error('网络异常，请稍后重试')
        }
        this.refreshCaptcha()
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  box-sizing: border-box;
  /* 原绿色 → 蓝灰，自上而下 */
  background: linear-gradient(180deg, #3d9b6b 0%, #475569 100%);
  position: relative;
}

.login-card {
  display: flex;
  width: 100%;
  max-width: 880px;
  min-height: 420px;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.18);
}

.login-left {
  flex: 1;
  min-width: 0;
  background: linear-gradient(165deg, #f8fafc 0%, #eef2ff 50%, #e0f2fe 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px 24px;
}

.illustration {
  width: 100%;
  max-width: 360px;
}
.illustration svg {
  width: 100%;
  height: auto;
  display: block;
}

.login-right {
  flex: 1;
  min-width: 0;
  padding: 48px 44px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.title {
  margin: 0 0 20px;
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
  text-align: center;
  letter-spacing: 0.5px;
}

.lock-banner {
  margin-bottom: 16px;
  padding: 10px 12px;
  font-size: 13px;
  line-height: 1.5;
  color: #b91c1c;
  background: #fef2f2;
  border: 1px solid #fecaca;
  border-radius: 8px;
  text-align: center;
}

.form-block {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.field-wrap {
  margin-bottom: 12px;
}

.field-error {
  margin: 6px 0 0;
  padding: 0 2px;
  font-size: 12px;
  line-height: 1.4;
  color: #dc2626;
  min-height: 0;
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
.inp:disabled {
  background: #f1f5f9;
  cursor: not-allowed;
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

.captcha-inp {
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
.captcha-canvas.is-disabled {
  opacity: 0.5;
  cursor: not-allowed;
  pointer-events: none;
}
.captcha-canvas:focus {
  outline: 2px solid #14b8a6;
  outline-offset: 2px;
}

.btn-login {
  width: 100%;
  height: 46px;
  margin-top: 8px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  background: #0d9488;
  cursor: pointer;
  transition: background 0.2s, transform 0.1s;
}
.btn-login:hover:not(:disabled) {
  background: #0f766e;
}
.btn-login:active:not(:disabled) {
  transform: scale(0.99);
}
.btn-login:disabled {
  opacity: 0.75;
  cursor: not-allowed;
}

.login-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  font-size: 13px;
}

.link-left {
  color: #64748b;
  text-decoration: none;
}
.link-left:hover {
  color: #0d9488;
}

.link-right {
  color: #7c3aed;
  text-decoration: none;
}
.link-right:hover {
  color: #6d28d9;
}

.corner-deco {
  position: fixed;
  right: 28px;
  bottom: 28px;
  pointer-events: none;
  opacity: 0.95;
}

@media (max-width: 768px) {
  .login-card {
    flex-direction: column;
    max-width: 420px;
  }
  .login-left {
    padding: 24px 20px 12px;
    max-height: 200px;
  }
  .illustration {
    max-width: 220px;
  }
  .login-right {
    padding: 28px 24px 36px;
  }
}
</style>
