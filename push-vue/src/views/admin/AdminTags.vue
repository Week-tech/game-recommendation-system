<template>
  <div>
    <div class="toolbar">
      <el-input v-model="tagName" placeholder="标签名称" style="width: 220px;" />
      <el-input-number v-model="sortOrder" :min="0" :step="1" style="width: 140px;" />
      <el-button type="primary" @click="createTag">新增标签</el-button>
    </div>

    <div class="pager-module">
      <el-table :data="pagedTags" :height="tableHeight" style="width:100%;margin-top:16px;">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="tagName" label="标签名称" />
        <el-table-column prop="sortOrder" label="排序" width="100" />
        <el-table-column label="操作" width="260">
          <template slot-scope="scope">
            <el-button size="mini" type="text" @click="startEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="text" style="color:#f56c6c" @click="deleteTag(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="tags.length"
          :current-page="currentPage"
          :page-size="pageSize"
          @current-change="(p)=>currentPage=p"
        />
      </div>
    </div>

    <el-dialog title="编辑标签" :visible.sync="dialogVisible" width="520px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="标签名称">
          <el-input v-model="editForm.tagName" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="editForm.sortOrder" :min="0" :step="1" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="saveEdit">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { adminCreateTag, adminDeleteTag, adminListTags, adminUpdateTag } from '../../api'

export default {
  name: 'AdminTags',
  data() {
    return {
      tags: [],
      currentPage: 1,
      pageSize: 8,
      tableHeight: 460,
      tagName: '',
      sortOrder: 0,
      dialogVisible: false,
      editForm: {
        id: null,
        tagName: '',
        sortOrder: 0
      }
    }
  },
  created() {
    this.load()
  },
  computed: {
    pagedTags() {
      const start = (this.currentPage - 1) * this.pageSize
      return this.tags.slice(start, start + this.pageSize)
    }
  },
  methods: {
    async load() {
      const res = await adminListTags()
      if (res.code === 0) {
        this.tags = res.data || []
        this.currentPage = 1
      }
    },
    async createTag() {
      if (!this.tagName) return this.$message.warning('请输入标签名称')
      const payload = { tagName: this.tagName, sortOrder: this.sortOrder }
      const res = await adminCreateTag(payload)
      if (res.code === 0) {
        this.$message.success('创建成功')
        this.tagName = ''
        this.sortOrder = 0
        await this.load()
      } else {
        this.$message.error(res.msg || '创建失败')
      }
    },
    startEdit(row) {
      this.editForm = { id: row.id, tagName: row.tagName, sortOrder: row.sortOrder }
      this.dialogVisible = true
    },
    async saveEdit() {
      const { id } = this.editForm
      const payload = { tagName: this.editForm.tagName, sortOrder: this.editForm.sortOrder }
      const res = await adminUpdateTag(id, payload)
      if (res.code === 0) {
        this.$message.success('更新成功')
        this.dialogVisible = false
        await this.load()
      } else {
        this.$message.error(res.msg || '更新失败')
      }
    },
    async deleteTag(id) {
      this.$confirm('确定删除该标签吗？删除会影响游戏标签关系。', '提示', {
        type: 'warning'
      }).then(async () => {
        const res = await adminDeleteTag(id)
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
</style>

