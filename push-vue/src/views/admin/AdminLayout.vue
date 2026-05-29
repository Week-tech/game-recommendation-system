<template>
  <el-container class="admin-shell">
    <el-aside width="200px" class="admin-aside">
      <el-menu
        :default-active="$route.path"
        class="admin-menu"
        router
      >
        <el-menu-item index="/admin/tags">标签管理</el-menu-item>
        <el-menu-item index="/admin/games">游戏管理</el-menu-item>
        <el-menu-item index="/admin/users">用户管理</el-menu-item>
        <el-menu-item index="/admin/banners">轮播图管理</el-menu-item>
      </el-menu>
    </el-aside>
    <el-main class="admin-main">
      <div class="admin-content">
        <router-view />
      </div>
    </el-main>
  </el-container>
</template>

<script>
export default {
  name: 'AdminLayout'
}
</script>

<style scoped>
.admin-shell {
  min-height: calc(100vh - 80px);
  border-radius: 14px;
  overflow: hidden;
  background: linear-gradient(180deg, rgba(17, 27, 42, 0.34) 0%, rgba(61, 72, 89, 0.28) 56%, rgba(140, 134, 122, 0.24) 100%);
}
.admin-aside {
  background: rgba(20, 30, 45, 0.86);
  border-right: 1px solid rgba(123, 142, 170, 0.28);
}
.admin-menu {
  border-right: none;
  background: transparent;
}
.admin-menu /deep/ .el-menu-item {
  color: #d2d9e3;
}
.admin-menu /deep/ .el-menu-item:hover {
  background: rgba(37, 53, 74, 0.85);
  color: #ecf2fa;
}
.admin-menu /deep/ .el-menu-item.is-active {
  color: #66a8ff;
  background: rgba(37, 53, 74, 0.95);
  font-weight: 700;
}
.admin-main {
  background: transparent;
}
.admin-content {
  background: rgba(230, 236, 245, 0.78);
  border: 1px solid rgba(124, 141, 167, 0.33);
  padding: 16px;
  border-radius: 10px;
  box-shadow: 0 14px 28px rgba(18, 26, 39, 0.18);
}
</style>

