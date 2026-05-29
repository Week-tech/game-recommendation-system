<template>
  <div>
    <div class="pager-module">
      <el-table :data="pagedUsers" :height="tableHeight" style="width:100%;" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" width="160" />
        <el-table-column label="角色" width="160">
          <template slot-scope="scope">
            <el-select
              v-model="scope.row.role"
              size="mini"
              placeholder="选择角色"
              style="width: 120px;"
              @change="onChangeRole(scope.row.id, scope.row.role)"
            >
              <el-option label="USER" value="USER" />
              <el-option label="ADMIN" value="ADMIN" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template slot-scope="scope">
            <el-switch
              :value="Number(scope.row.status) === 1"
              active-value="1"
              inactive-value="0"
              @change="(v)=>onStatusChange(scope.row.id, v)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template slot-scope="scope">
            <el-button size="mini" type="text" @click="openEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="text" style="color:#f56c6c" @click="deleteUser(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="users.length"
          :current-page="currentPage"
          :page-size="pageSize"
          @current-change="(p)=>currentPage=p"
        />
      </div>
    </div>

    <el-dialog title="编辑用户" :visible.sync="dialogVisible" width="520px">
      <el-form :model="editForm" label-width="100px" size="small">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="editForm.role" style="width: 200px;">
            <el-option label="USER" value="USER" />
            <el-option label="ADMIN" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status" style="width: 200px;">
            <el-option :value="1" label="启用" />
            <el-option :value="0" label="禁用" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEdit">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { adminDeleteUser, adminListUsers, adminUpdateUser, adminUpdateUserRole, adminUpdateUserStatus } from '../../api'

export default {
  name: 'AdminUsers',
  data() {
    return {
      users: [],
      currentPage: 1,
      pageSize: 8,
      tableHeight: 460,
      loading: false,
      dialogVisible: false,
      editId: null,
      editForm: {
        nickname: '',
        role: 'USER',
        status: 1
      }
    }
  },
  created() {
    this.load()
  },
  computed: {
    pagedUsers() {
      const start = (this.currentPage - 1) * this.pageSize
      return this.users.slice(start, start + this.pageSize)
    }
  },
  methods: {
    async load() {
      this.loading = true
      try {
        const res = await adminListUsers()
        if (res.code === 0) {
          this.users = res.data || []
          this.currentPage = 1
        }
      } finally {
        this.loading = false
      }
    },
    async onStatusChange(id, status) {
      const res = await adminUpdateUserStatus(id, status)
      if (res.code === 0) {
        this.$message.success('用户状态已更新')
        await this.load()
      } else {
        this.$message.error(res.msg || '更新失败')
        await this.load()
      }
    }
    ,
    async onChangeRole(id, role) {
      const res = await adminUpdateUserRole(id, role)
      if (res.code === 0) {
        this.$message.success('角色已更新')
      } else {
        this.$message.error(res.msg || '更新失败')
        await this.load()
      }
    },
    openEdit(row) {
      this.editId = row.id
      this.editForm = {
        nickname: row.nickname || '',
        role: row.role || 'USER',
        status: row.status === 1 ? 1 : 0
      }
      this.dialogVisible = true
    },
    async saveEdit() {
      if (!this.editId) return
      const payload = {
        nickname: this.editForm.nickname,
        role: this.editForm.role,
        status: this.editForm.status
      }
      const res = await adminUpdateUser(this.editId, payload)
      if (res.code === 0) {
        this.$message.success('用户已更新')
        this.dialogVisible = false
        await this.load()
      } else {
        this.$message.error(res.msg || '保存失败')
      }
    },
    async deleteUser(id) {
      this.$confirm('确定删除该用户吗？删除后会连带删除其兴趣标签。', '提示', { type: 'warning' })
        .then(async () => {
          const res = await adminDeleteUser(id)
          if (res.code === 0) {
            this.$message.success('删除成功')
            await this.load()
          } else {
            this.$message.error(res.msg || '删除失败')
          }
        })
        .catch(() => {})
    }
  }
}
</script>

<style scoped>
.pager-module {
  margin-top: 10px;
}
.pager {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}
</style>

