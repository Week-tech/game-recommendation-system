<template>
  <div>
    <el-checkbox-group
      v-model="selected"
      class="tag-selector"
    >
      <el-checkbox
        v-for="t in tags"
        :key="t.id"
        :label="Number(t.id)"
        :disabled="!isChecked(t.id) && innerValue.length >= max"
      >
        {{ t.tagName }}
      </el-checkbox>
    </el-checkbox-group>
    <div class="hint">最多选择 {{ max }} 个标签</div>
  </div>
</template>

<script>
import { apiListTags } from '../api'

export default {
  name: 'TagSelector',
  props: {
    value: {
      type: Array,
      default: () => []
    },
    max: {
      type: Number,
      default: 6
    }
  },
  data() {
    return {
      tags: [],
      innerValue: []
    }
  },
  computed: {
    selected: {
      get() {
        return this.innerValue
      },
      set(v) {
        let arr = Array.isArray(v) ? v.map(n => Number(n)) : []
        if (arr.length > this.max) {
          this.$message.warning(`最多选择 ${this.max} 个标签`)
          arr = arr.slice(0, this.max)
        }
        this.innerValue = arr
        this.$emit('input', arr)
      }
    }
  },
  watch: {
    value: {
      immediate: true,
      handler(v) {
        const arr = Array.isArray(v) ? v : []
        // 统一转成 Number，避免字符串/数字不相等导致回显失效
        this.innerValue = arr.slice(0, this.max).map(n => Number(n))
      }
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      const res = await apiListTags()
      // 后端返回结构：{ code,msg,data }
      const list = res && res.data ? res.data : (res.data || res)
      this.tags = (list || []).map(t => ({
        ...t,
        id: Number(t.id)
      }))
    },
    isChecked(id) {
      return this.innerValue.includes(Number(id))
    }
  }
}
</script>

<style scoped>
.tag-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 18px;
}
.hint {
  margin-top: 6px;
  color: #999;
  font-size: 12px;
}
</style>

