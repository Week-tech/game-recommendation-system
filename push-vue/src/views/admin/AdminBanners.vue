<template>
  <div>
    <div class="toolbar">
      <el-button type="primary" @click="openCreate">新增轮播图</el-button>
      <el-button @click="load" :loading="loading">刷新</el-button>
    </div>

    <div class="pager-module">
      <el-table :data="pagedBanners" :height="tableHeight" style="width:100%;margin-top:16px;" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="160" />
        <el-table-column label="图片" width="120">
          <template slot-scope="scope">
            <img v-if="scope.row.imageUrl" :src="bannerPreviewSrc(scope.row.imageUrl)" class="thumb" />
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="90" />
        <el-table-column label="关联游戏" min-width="160">
          <template slot-scope="scope">{{ gameLabel(scope.row) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template slot-scope="scope">{{ Number(scope.row.status) === 1 ? '启用' : '禁用' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template slot-scope="scope">
            <el-button size="mini" type="text" @click="openEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="text" style="color:#f56c6c" @click="deleteBanner(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="banners.length"
          :current-page="currentPage"
          :page-size="pageSize"
          @current-change="(p)=>currentPage=p"
        />
      </div>
    </div>

    <el-dialog :title="editId ? '编辑轮播图' : '新增轮播图'" :visible.sync="dialogVisible" width="760px" @close="resetForm">
      <el-form :model="form" label-width="100px" size="small">
        <el-form-item label="标题">
          <el-input v-model="form.title" style="width: 420px;" />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            action="/api/uploads/covers"
            :headers="uploadHeaders"
            :show-file-list="false"
            accept="image/*"
            :before-upload="beforeUpload"
            :on-success="onUploadSuccess"
          >
            <el-button size="small" type="primary">上传图片</el-button>
          </el-upload>
          <div v-if="form.imageUrl" style="margin-top:10px;">
            <img :src="bannerPreviewSrc(form.imageUrl)" class="preview" />
          </div>
        </el-form-item>
        <el-form-item label="关联游戏" required>
          <el-select
            v-model="form.gameId"
            filterable
            clearable
            placeholder="输入关键字筛选或点击选择游戏"
            style="width: 420px;"
            :loading="gamesLoading"
          >
            <el-option v-for="g in games" :key="g.id" :label="g.gameName" :value="g.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :step="1" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 120px;">
            <el-option :value="1" label="启用" />
            <el-option :value="0" label="禁用" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="saveBanner">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  adminCreateBanner,
  adminDeleteBanner,
  adminListBanners,
  adminListGames,
  adminUpdateBanner
} from '../../api'
import { getToken } from '../../utils/auth'

export default {
  name: 'AdminBanners',
  data() {
    return {
      loading: false,
      banners: [],
      currentPage: 1,
      pageSize: 8,
      tableHeight: 460,
      dialogVisible: false,
      editId: null,
      games: [],
      gamesLoading: false,
      form: {
        title: '',
        imageUrl: '',
        gameId: null,
        sortOrder: 0,
        status: 1
      }
    }
  },
  created() {
    this.load()
  },
  computed: {
    pagedBanners() {
      const start = (this.currentPage - 1) * this.pageSize
      return this.banners.slice(start, start + this.pageSize)
    },
    uploadHeaders() {
      const token = getToken()
      return token ? { Authorization: `Bearer ${token}` } : {}
    }
  },
  methods: {
    gameLabel(row) {
      if (row.gameId != null && row.gameId !== '') {
        const g = this.games.find(x => Number(x.id) === Number(row.gameId))
        return g ? g.gameName : `游戏 #${row.gameId}`
      }
      if (row.linkUrl) return '外链（旧数据）'
      return '—'
    },
    bannerPreviewSrc(url) {
      const u = url ? String(url) : ''
      if (!u) return ''
      if (/^https?:\/\//i.test(u)) return u
      const filename = u.split('/').pop()
      return `http://localhost:8080/api/uploads/covers/${filename}`
    },
    beforeUpload(file) {
      const isImage = file && file.type && file.type.startsWith('image/')
      if (!isImage) this.$message.error('请选择图片文件')
      return isImage
    },
    onUploadSuccess(res) {
      if (res && res.code === 0) {
        this.form.imageUrl = res.data
        this.$message.success('图片上传成功')
      } else {
        this.$message.error((res && (res.msg || res.message)) || '上传失败')
      }
    },
    async load() {
      this.loading = true
      try {
        const [bRes, gRes] = await Promise.all([adminListBanners(), adminListGames()])
        if (gRes.code === 0) this.games = gRes.data || []
        if (bRes.code === 0) {
          this.banners = bRes.data || []
          this.currentPage = 1
        }
      } finally {
        this.loading = false
      }
    },
    async ensureGamesForDialog() {
      if (this.games.length) return
      this.gamesLoading = true
      try {
        const gRes = await adminListGames()
        if (gRes.code === 0) this.games = gRes.data || []
      } finally {
        this.gamesLoading = false
      }
    },
    resetForm() {
      this.editId = null
      this.form = {
        title: '',
        imageUrl: '',
        gameId: null,
        sortOrder: 0,
        status: 1
      }
    },
    async openCreate() {
      this.resetForm()
      await this.ensureGamesForDialog()
      this.dialogVisible = true
    },
    async openEdit(row) {
      this.editId = row.id
      await this.ensureGamesForDialog()
      this.form = {
        title: row.title || '',
        imageUrl: row.imageUrl || '',
        gameId: row.gameId != null ? Number(row.gameId) : null,
        sortOrder: row.sortOrder == null ? 0 : row.sortOrder,
        status: row.status == null ? 1 : row.status
      }
      this.dialogVisible = true
    },
    async saveBanner() {
      if (!this.form.title) return this.$message.warning('请输入标题')
      if (!this.form.imageUrl) return this.$message.warning('请上传轮播图图片')
      if (this.form.gameId == null || this.form.gameId === '') {
        return this.$message.warning('请选择关联游戏')
      }
      const payload = {
        bannerType: 'GAME',
        gameId: Number(this.form.gameId),
        title: this.form.title,
        imageUrl: this.form.imageUrl,
        linkUrl: '',
        sortOrder: this.form.sortOrder,
        status: this.form.status
      }
      try {
        const res = this.editId
          ? await adminUpdateBanner(this.editId, payload)
          : await adminCreateBanner(payload)
        if (res.code === 0) {
          this.$message.success(this.editId ? '更新成功' : '创建成功')
          this.dialogVisible = false
          await this.load()
        } else {
          this.$message.error(res.msg || '保存失败')
        }
      } catch (e) {
        const status = e && e.response ? e.response.status : 0
        if (status === 401 || status === 403) {
          this.$message.error('权限校验失败，请重新登录管理员账号后再试')
          this.$router.push('/login')
          return
        }
        this.$message.error('保存失败，请稍后重试')
      }
    },
    async deleteBanner(id) {
      this.$confirm('确定删除该轮播图吗？', '提示', { type: 'warning' }).then(async () => {
        const res = await adminDeleteBanner(id)
        if (res.code === 0) {
          this.$message.success('删除成功')
          await this.load()
        } else {
          this.$message.error(res.msg || '删除失败')
        }
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 12px;
  align-items: center;
}
.pager-module {
  margin-top: 10px;
}
.pager {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}
.thumb {
  width: 80px;
  height: 44px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #eee;
}
.preview {
  width: 320px;
  height: 160px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid #eee;
}
</style>
