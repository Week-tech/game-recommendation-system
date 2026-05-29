<template>
  <el-container class="layout-shell">
    <el-header height="64px" class="header-shell">
      <div class="header">
        <div class="left">
          <div class="brand" @click="$router.push('/home')">Push 游戏推荐</div>
          <el-menu
            :default-active="$route.path"
            mode="horizontal"
            router
            background-color="#0f172a"
            text-color="#cbd5e1"
            active-text-color="#60a5fa"
            class="menu"
          >
            <el-menu-item index="/home">首页</el-menu-item>
            <el-menu-item index="/games">游戏搜索</el-menu-item>
            <el-menu-item v-if="role === 'ADMIN'" index="/admin/tags">管理</el-menu-item>
          </el-menu>
        </div>
        <div class="right">
          <div v-if="token" class="user">
            <el-dropdown trigger="click" @command="onDropdown">
              <span class="avatar-wrap">
                <img class="avatar" :src="avatarUrl" />
              </span>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="center">
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item v-if="role === 'ADMIN'" command="admin">
                  管理后台
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
          <div v-else>
            <el-button type="primary" size="small" class="login-btn" @click="$router.push('/login')">登录</el-button>
          </div>
        </div>
      </div>
    </el-header>
    <el-main class="main-shell">
      <router-view />
    </el-main>
  </el-container>
</template>

<script>
import { apiMe } from '../api'
import { clearAuth, getRole, getToken } from '../utils/auth'

export default {
  name: 'FrontLayout',
  data() {
    return {
      profile: null,
      loading: false
    }
  },
  computed: {
    token() {
      return getToken()
    },
    role() {
      return getRole()
    },
    avatarUrl() {
      if (this.profile && this.profile.avatarPath) {
        // 后端通过安全接口返回头像：/api/uploads/avatars/{filename}
        const ap = this.profile.avatarPath || ''
        const filename = String(ap).split('/').pop()
        return `http://localhost:8080/api/uploads/avatars/${filename}`
      }
      return 'https://dummyimage.com/40x40/409eff/ffffff.png&text=U'
    }
  },
  watch: {
    token: {
      immediate: true,
      handler: async function (v) {
        if (!v) {
          this.profile = null
          return
        }
        try {
          const res = await apiMe()
          if (res.code === 0) this.profile = res.data || null
        } catch (e) {
          // token 无效
          this.profile = null
        }
      }
    }
  },
  methods: {
    async onDropdown(command) {
      if (command === 'center') this.$router.push('/center')
      if (command === 'admin') this.$router.push('/admin/tags')
      if (command === 'logout') {
        clearAuth()
        this.$router.push('/login')
        this.profile = null
      }
    }
  }
}
</script>

<style scoped>
.layout-shell {
  min-height: 100vh;
  background: linear-gradient(180deg, #0f1f3a 0%, #1e2f49 28%, #7b715f 72%, #b3a894 100%);
}
.header-shell {
  background: rgba(15, 31, 58, 0.86);
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  box-shadow: 0 8px 20px rgba(2, 6, 23, 0.35);
  backdrop-filter: blur(4px);
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
}
.left {
  display: flex;
  align-items: center;
  gap: 22px;
}
.brand {
  font-weight: 700;
  cursor: pointer;
  color: #60a5fa;
  text-shadow: 0 2px 8px rgba(59, 130, 246, 0.35);
}
.menu {
  border-bottom: none;
  background: transparent !important;
}
.menu /deep/ .el-menu-item {
  color: #cbd5e1 !important;
}
.menu /deep/ .el-menu-item.is-active {
  color: #60a5fa !important;
  font-weight: 700;
}
.menu /deep/ .el-menu-item:hover {
  color: #e2e8f0 !important;
  background: rgba(30, 41, 59, 0.8) !important;
}
.right {
  display: flex;
  align-items: center;
}
.avatar-wrap {
  cursor: pointer;
}
.avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid rgba(148, 163, 184, 0.35);
  box-shadow: 0 0 0 2px rgba(30, 41, 59, 0.55);
}
.user {
  display: flex;
  align-items: center;
}
.login-btn {
  box-shadow: 0 6px 16px rgba(59, 130, 246, 0.35);
}
.main-shell {
  padding-top: 8px;
  background: transparent;
}
</style>

