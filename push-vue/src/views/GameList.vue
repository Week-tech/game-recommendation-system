<template>
  <div class="page game-list-page">
    <el-card class="search-card">
      <div class="search">
        <el-input
          v-model="keyword"
          placeholder="输入游戏名称关键字"
          style="width: 320px;"
          clearable
        />
        <div class="tags">
          <TagSelector v-model="tagIds" :max="6" />
        </div>
        <div class="actions">
          <el-button type="primary" @click="doSearch">搜索</el-button>
          <el-button @click="reset">重置</el-button>
        </div>
      </div>
    </el-card>

    <div class="section">
      <div class="section-title">搜索结果</div>
      <div class="grid">
        <GameCard v-for="g in games" :key="g.id" :game="g" variant="home-hero" />
      </div>
      <div v-if="games.length === 0" class="empty">暂无结果</div>
    </div>
  </div>
</template>

<script>
import { apiSearchGames } from '../api'
import TagSelector from '../components/TagSelector.vue'
import GameCard from '../components/GameCard.vue'

export default {
  name: 'GameList',
  components: { TagSelector, GameCard },
  data() {
    return {
      keyword: '',
      tagIds: [],
      games: []
    }
  },
  created() {
    this.initFromQuery()
    this.doSearch()
  },
  methods: {
    initFromQuery() {
      const tagIds = this.$route.query.tagIds
      if (tagIds) {
        this.tagIds = String(tagIds).split(',').map(s => Number(s)).filter(n => !isNaN(n))
      }
      if (this.$route.query.keyword) this.keyword = this.$route.query.keyword
    },
    async doSearch() {
      // 后端/安全策略：keyword 为空字符串时可能导致 403
      // 所以 keyword 为空则不传该参数
      const params = {
        tagIds: this.tagIds && this.tagIds.length ? this.tagIds.join(',') : undefined,
        limit: 20
      }
      if (this.keyword && String(this.keyword).trim()) {
        params.keyword = this.keyword.trim()
      }
      const res = await apiSearchGames(params)
      if (res.code === 0) this.games = res.data || []
    },
    reset() {
      this.keyword = ''
      this.tagIds = []
      this.doSearch()
    }
  }
}
</script>

<style scoped>
/* 与游戏详情页统一的深蓝 → 黄灰主题 */
.page {
  padding: 10px 8px 16px;
}
.game-list-page {
  padding: 4px 4px 8px;
  background: transparent;
  border-radius: 14px;
  --d-cream: #ebe6dc;
  --d-muted: #a39a8a;
  --d-warm-line: rgba(210, 198, 175, 0.35);
  --grad-page: linear-gradient(
    168deg,
    rgba(15, 31, 58, 0.97) 0%,
    rgba(26, 45, 74, 0.95) 26%,
    rgba(55, 62, 54, 0.92) 58%,
    rgba(179, 168, 148, 0.9) 100%
  );
  --grad-block: linear-gradient(
    180deg,
    rgba(18, 32, 54, 0.78) 0%,
    rgba(48, 54, 48, 0.72) 52%,
    rgba(130, 120, 102, 0.62) 100%
  );
}
.game-list-page /deep/ .search-card {
  background: var(--grad-page);
  border: 1px solid var(--d-warm-line);
  box-shadow: 0 18px 48px rgba(6, 12, 24, 0.45);
  color: var(--d-cream);
}
.game-list-page /deep/ .search-card .el-card__body {
  color: var(--d-cream);
}
.game-list-page /deep/ .search-card .el-input__inner {
  background: rgba(8, 18, 36, 0.55);
  border-color: rgba(200, 188, 165, 0.32);
  color: var(--d-cream);
}
.game-list-page /deep/ .search-card .el-input__inner::placeholder {
  color: var(--d-muted);
}
.game-list-page /deep/ .search-card .el-checkbox__label {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(200, 188, 165, 0.28);
  color: var(--d-cream);
}
.game-list-page /deep/ .search-card .el-checkbox__input.is-checked + .el-checkbox__label {
  background: linear-gradient(90deg, rgba(59, 130, 246, 0.85) 0%, rgba(6, 182, 212, 0.75) 100%);
  color: #fff;
  border-color: transparent;
}
.search {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}
.tags {
  flex: 1;
}
.actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 8px;
}
.section {
  padding: 18px;
  margin: 16px 8px;
  border-radius: 12px;
  background: var(--grad-block);
  border: 1px solid rgba(200, 188, 165, 0.22);
  box-shadow:
    inset 0 1px 0 rgba(255, 248, 233, 0.06),
    0 10px 28px rgba(0, 0, 0, 0.2);
}
.section-title {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 12px;
  color: var(--d-cream);
}
.grid {
  margin-top: 10px;
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  column-gap: 26px;
  row-gap: 28px;
  padding: 22px;
  border-radius: 14px;
  background: linear-gradient(
    165deg,
    rgba(22, 38, 62, 0.55) 0%,
    rgba(52, 56, 50, 0.48) 100%
  );
  border: 1px solid rgba(200, 188, 165, 0.2);
  box-shadow:
    inset 0 1px 0 rgba(255, 248, 233, 0.05),
    0 8px 22px rgba(0, 0, 0, 0.18);
}
.empty {
  color: var(--d-muted);
  padding: 12px 0;
}
</style>

