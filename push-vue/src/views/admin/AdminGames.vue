<template>
  <div>
    <div class="toolbar">
      <el-button type="primary" @click="openCreate">新增游戏</el-button>
      <el-button @click="load" :loading="loading">刷新</el-button>
    </div>

    <div class="pager-module">
      <el-table :data="pagedGames" :height="tableHeight" style="width:100%;margin-top:16px;" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="gameName" label="游戏名称" />
        <el-table-column prop="isHot" label="是否热门" width="110">
          <template slot-scope="scope">{{ scope.row.isHot === 1 ? '是' : '否' }}</template>
        </el-table-column>
        <el-table-column prop="isNew" label="是否新游" width="110">
          <template slot-scope="scope">{{ scope.row.isNew === 1 ? '是' : '否' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template slot-scope="scope">{{ scope.row.status === 1 ? '启用' : '禁用' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="320">
          <template slot-scope="scope">
            <el-button size="mini" type="text" @click="$router.push(`/game/${scope.row.id}`)">详情</el-button>
            <el-button size="mini" type="text" @click="openEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="text" style="color:#f56c6c" @click="deleteGame(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="games.length"
          :current-page="currentPage"
          :page-size="pageSize"
          @current-change="(p)=>currentPage=p"
        />
      </div>
    </div>

    <el-dialog :title="editId ? '编辑游戏' : '新增游戏'" :visible.sync="dialogVisible" width="860px" @close="resetForm">
      <el-form :model="form" label-width="110px" size="small">
        <el-form-item label="游戏名称">
          <el-input v-model="form.gameName" style="width: 420px;" />
        </el-form-item>
        <el-form-item label="游戏封面">
          <div class="cover-upload">
            <el-upload
              class="uploader"
              action="/api/uploads/covers"
              :headers="uploadHeaders"
              :show-file-list="false"
              accept="image/*"
              :before-upload="beforeCoverUpload"
              :on-success="onCoverUploadSuccess"
            >
              <el-button size="small" type="primary">上传封面</el-button>
            </el-upload>

            <div v-if="coverPreviewSrc" class="preview">
              <img :src="coverPreviewSrc" class="preview-img" />
            </div>
          </div>
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.gameDescription" type="textarea" :rows="3" style="width: 420px;" />
        </el-form-item>
        <el-form-item label="外部链接">
          <el-input v-model="form.webUrl" style="width: 420px;" />
        </el-form-item>
        <el-form-item label="上架日期">
          <el-date-picker v-model="form.releasedAt" type="date" placeholder="选择日期" value-format="yyyy-MM-dd" />
        </el-form-item>

        <el-form-item label="热门开关">
          <el-switch v-model="form.isHot" :active-value="1" :inactive-value="0" />
          <el-input-number v-model="form.hotRank" :min="0" :step="1" style="margin-left:12px;" :disabled="form.isHot !== 1" />
        </el-form-item>
        <el-form-item label="新游开关">
          <el-switch v-model="form.isNew" :active-value="1" :inactive-value="0" />
          <el-input-number v-model="form.newRank" :min="0" :step="1" style="margin-left:12px;" :disabled="form.isNew !== 1" />
        </el-form-item>

        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 120px;">
            <el-option :value="1" label="启用" />
            <el-option :value="0" label="禁用" />
          </el-select>
        </el-form-item>
        <el-form-item label="默认排序">
          <el-input-number v-model="form.sortOrder" :min="0" :step="1" />
        </el-form-item>
        <el-form-item label="标签（最多6个）">
          <TagSelector v-model="form.tagIds" :max="6" />
        </el-form-item>
        <el-form-item label="详情图（可多张）">
          <el-upload
            action="/api/uploads/covers"
            :headers="uploadHeaders"
            :show-file-list="false"
            accept="image/*"
            multiple
            :before-upload="beforeDetailUpload"
            :on-success="onDetailUploadSuccess"
          >
            <el-button size="small" type="primary">上传详情图</el-button>
          </el-upload>
          <div class="detail-preview-list" v-if="form.detailImageUrls.length">
            <div class="detail-preview-item" v-for="(u, idx) in form.detailImageUrls" :key="`${u}-${idx}`">
              <img :src="toCoverSrc(u)" class="detail-preview-img" />
              <i class="el-icon-close remove-icon" @click="removeDetailImage(idx)"></i>
            </div>
          </div>
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="saveGame">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  apiGameDetail,
  adminCreateGame,
  adminDeleteGame,
  adminListGameDetailImages,
  adminListGames,
  adminSaveGameDetailImages,
  adminUpdateGame
} from '../../api'
import TagSelector from '../../components/TagSelector.vue'
import { getToken } from '../../utils/auth'

export default {
  name: 'AdminGames',
  components: { TagSelector },
  data() {
    return {
      loading: false,
      games: [],
      currentPage: 1,
      pageSize: 8,
      tableHeight: 460,
      dialogVisible: false,
      editId: null,
      form: {
        gameName: '',
        coverUrl: '',
        gameDescription: '',
        webUrl: '',
        releasedAt: null,
        isHot: 0,
        hotRank: 0,
        isNew: 0,
        newRank: 0,
        status: 1,
        sortOrder: 0,
        tagIds: [],
        detailImageUrls: []
      }
    }
  },
  computed: {
    coverPreviewSrc() {
      const u = this.form && this.form.coverUrl ? String(this.form.coverUrl) : ''
      if (!u) return ''
      if (/^https?:\/\//i.test(u)) return u
      const filename = u.split('/').pop()
      return `http://localhost:8080/api/uploads/covers/${filename}`
    },
    pagedGames() {
      const start = (this.currentPage - 1) * this.pageSize
      return this.games.slice(start, start + this.pageSize)
    },
    uploadHeaders() {
      const token = getToken()
      return token ? { Authorization: `Bearer ${token}` } : {}
    }
  },
  created() {
    this.load()
  },
  methods: {
    beforeCoverUpload(file) {
      const isImage = file && file.type && file.type.startsWith('image/')
      if (!isImage) this.$message.error('请选择图片文件')
      return isImage
    },
    onCoverUploadSuccess(res) {
      // 返回：{ code,msg,data }，data 是相对路径 uploads/covers/{filename}
      if (res && res.code === 0) {
        this.form.coverUrl = res.data
        this.$message.success('封面上传成功')
      } else {
        this.$message.error((res && (res.msg || res.message)) || '上传失败')
      }
    },
    async load() {
      this.loading = true
      try {
        const res = await adminListGames()
        if (res.code === 0) {
          this.games = res.data || []
          this.currentPage = 1
        }
      } finally {
        this.loading = false
      }
    },
    resetForm() {
      this.editId = null
      this.form = {
        gameName: '',
        coverUrl: '',
        gameDescription: '',
        webUrl: '',
        releasedAt: null,
        isHot: 0,
        hotRank: 0,
        isNew: 0,
        newRank: 0,
        status: 1,
        sortOrder: 0,
        tagIds: [],
        detailImageUrls: []
      }
    },
    openCreate() {
      this.dialogVisible = true
      this.resetForm()
    },
    openEdit(row) {
      this.dialogVisible = true
      this.editId = row.id
      this.form = {
        gameName: row.gameName,
        coverUrl: row.coverUrl,
        gameDescription: row.gameDescription,
        webUrl: row.webUrl,
        releasedAt: row.releasedAt || null,
        isHot: row.isHot,
        hotRank: row.hotRank,
        isNew: row.isNew,
        newRank: row.newRank,
        status: row.status,
        sortOrder: row.sortOrder,
        tagIds: [],
        detailImageUrls: []
      }
      this.loadGameTags(row.id)
      this.loadGameDetailImages(row.id)
    },
    async loadGameTags(gameId) {
      try {
        const res = await apiGameDetail(gameId)
        if (res.code === 0 && res.data && Array.isArray(res.data.tags)) {
          this.form.tagIds = res.data.tags.map(t => t.id).slice(0, 6)
        }
      } catch (e) {
        // ignore
      }
    },
    async saveGame() {
      if (!this.form.gameName) return this.$message.warning('请输入游戏名称')
      const payload = {
        ...this.form,
        // ElDatePicker 返回 yyyy-MM-dd 字符串，后端字段 releasedAt 为 date，JSON 能自动映射
        tagIds: this.form.tagIds || []
      }
      if (!this.editId) {
        const res = await adminCreateGame(payload)
        if (res.code === 0) {
          await this.saveDetailImagesByText(res.data && res.data.id ? res.data.id : null)
          this.$message.success('创建成功')
          this.dialogVisible = false
          await this.load()
        } else this.$message.error(res.msg || '创建失败')
      } else {
        const res = await adminUpdateGame(this.editId, payload)
        if (res.code === 0) {
          await this.saveDetailImagesByText(this.editId)
          this.$message.success('更新成功')
          this.dialogVisible = false
          await this.load()
        } else this.$message.error(res.msg || '更新失败')
      }
    },
    async deleteGame(id) {
      this.$confirm('确定删除该游戏吗？', '提示', { type: 'warning' }).then(async () => {
        const res = await adminDeleteGame(id)
        if (res.code === 0) {
          this.$message.success('删除成功')
          await this.load()
        } else {
          this.$message.error(res.msg || '删除失败')
        }
      }).catch(() => {})
    },
    async loadGameDetailImages(gameId) {
      try {
        const res = await adminListGameDetailImages(gameId)
        if (res.code === 0) {
          this.form.detailImageUrls = (res.data || []).map(i => i.imageUrl).filter(Boolean)
        }
      } catch (e) {
        // ignore
      }
    },
    beforeDetailUpload(file) {
      const isImage = file && file.type && file.type.startsWith('image/')
      if (!isImage) this.$message.error('请选择图片文件')
      return isImage
    },
    onDetailUploadSuccess(res) {
      if (res && res.code === 0 && res.data) {
        this.form.detailImageUrls.push(res.data)
        this.$message.success('详情图上传成功')
      } else {
        this.$message.error((res && (res.msg || res.message)) || '上传失败')
      }
    },
    removeDetailImage(idx) {
      this.form.detailImageUrls.splice(idx, 1)
    },
    toCoverSrc(u) {
      const s = u ? String(u) : ''
      if (!s) return ''
      if (/^https?:\/\//i.test(s)) return s
      const filename = s.split('/').pop()
      return `http://localhost:8080/api/uploads/covers/${filename}`
    },
    async saveDetailImagesByText(gameId) {
      if (!gameId) return
      const urls = (this.form.detailImageUrls || []).map(s => String(s).trim()).filter(Boolean)
      await adminSaveGameDetailImages(gameId, { imageUrls: urls })
    }
  }
}
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 10px;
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
.detail-preview-list {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.detail-preview-item {
  width: 120px;
  height: 78px;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid #dcdfe6;
  position: relative;
}
.detail-preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.remove-icon {
  position: absolute;
  top: 4px;
  right: 4px;
  color: #fff;
  background: rgba(0, 0, 0, 0.45);
  border-radius: 50%;
  cursor: pointer;
  font-size: 12px;
  padding: 2px;
}
</style>

