<template>
  <div class="card" :class="cardRootClass">
    <div class="cover" @click="$router.push(`/game/${game.id}`)">
      <img :src="coverSrc" :alt="game.gameName" />
      <div v-if="isHeroVariant" class="cover-mask"></div>
    </div>
    <div class="name" :class="{ 'hero-name': isHeroVariant }" @click="$router.push(`/game/${game.id}`)">
      {{ game.gameName }}
    </div>
    <div class="meta" :class="{ 'hero-meta': isHeroVariant }">
      <template v-if="isHeroVariant">
        <span class="stat">{{ isCompactHero ? '★×5' : '★ ★ ★ ★ ★' }}</span>
        <span class="stat">{{ compactInstallText }}</span>
        <div class="chips">
          <span v-for="t in gameTags" :key="t" class="chip">{{ t }}</span>
        </div>
      </template>
      <template v-else>
        <span v-if="game.isHot === 1">热门</span>
        <span v-if="game.isNew === 1">新游</span>
      </template>
    </div>
  </div>
</template>

<script>
export default {
  name: 'GameCard',
  props: {
    game: {
      type: Object,
      required: true
    },
    variant: {
      type: String,
      default: 'default'
    }
  },
  computed: {
    isHeroVariant() {
      return this.variant === 'home-hero' || this.variant === 'home-hero-compact'
    },
    isCompactHero() {
      return this.variant === 'home-hero-compact'
    },
    cardRootClass() {
      if (!this.isHeroVariant) return {}
      return {
        'hero-card': true,
        'hero-card--compact': this.isCompactHero
      }
    },
    compactInstallText() {
      if (!this.isCompactHero) return this.installText
      const rank = Number(this.game && this.game.hotRank ? this.game.hotRank : 0)
      if (rank > 0) return `${rank}万`
      return this.game && this.game.isNew === 1 ? '<1万' : '10万'
    },
    coverSrc() {
      const u = this.game && this.game.coverUrl ? String(this.game.coverUrl) : ''
      if (!u) return ''
      if (/^https?:\/\//i.test(u)) return u
      const filename = u.split('/').pop()
      return `http://localhost:8080/api/uploads/covers/${filename}`
    },
    installText() {
      // 首页大卡片展示一个更“商业化”的文案
      const rank = Number(this.game && this.game.hotRank ? this.game.hotRank : 0)
      if (rank > 0) return `${rank}万人安装`
      return this.game && this.game.isNew === 1 ? '小于1万人安装' : '10万人安装'
    },
    gameTags() {
      const tags = Array.isArray(this.game && this.game.tags) ? this.game.tags : []
      const names = tags
        .map(t => (t && t.tagName ? String(t.tagName).trim() : ''))
        .filter(Boolean)
        .slice(0, 2)
      if (names.length) return names
      const fallback = []
      if (this.game && Number(this.game.isHot) === 1) fallback.push('热门推荐')
      if (this.game && Number(this.game.isNew) === 1) fallback.push('新游')
      return fallback.length ? fallback : ['未分类']
    }
  }
}
</script>

<style scoped>
.card {
  width: 220px;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 12px;
  overflow: hidden;
  background: #f1f5f9;
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.14);
}
.cover {
  height: 120px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #dbe4ef;
}
.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.name {
  padding: 10px 12px 0;
  font-weight: 600;
  color: #0f172a;
  cursor: pointer;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.meta {
  padding: 8px 12px 12px;
  font-size: 12px;
  display: flex;
  gap: 8px;
  align-items: center;
}
.meta span {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 600;
  line-height: 1.4;
}
.meta span:nth-child(1) {
  background: rgba(239, 68, 68, 0.14);
  color: #b91c1c;
  border: 1px solid rgba(239, 68, 68, 0.3);
}
.meta span:nth-child(2) {
  margin-left: 0 !important;
  background: rgba(59, 130, 246, 0.15);
  color: #1d4ed8;
  border: 1px solid rgba(59, 130, 246, 0.3);
}

.hero-card {
  width: 100%;
  max-width: 180px;
  margin: 0 auto;
  border-radius: 14px;
  border: none;
  background: linear-gradient(180deg, #c4b79e 0%, #8a7f70 42%, #1f3557 100%);
  box-shadow: 0 12px 28px rgba(2, 6, 23, 0.35);
}
.hero-card .cover {
  height: auto;
  aspect-ratio: 3 / 3;
  background: #fff;
  position: relative;
  overflow: hidden;
}
.hero-card .cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  transition: transform 0.5s ease;
}
.hero-card:hover .cover img {
  transform: scale(1.01);
}
.cover-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.08) 22%, rgba(2, 6, 23, 0.8) 100%);
}
.hero-name {
  margin-top: -62px;
  position: relative;
  z-index: 2;
  color: #f8fafc;
  font-size: 16px;
  font-weight: 700;
  text-shadow: 0 6px 16px rgba(0, 0, 0, 0.55);
  padding: 0 12px;
}
.hero-meta {
  position: relative;
  z-index: 2;
  color: #e5e7eb;
  padding: 6px 12px 10px;
  display: block;
}
.hero-meta .stat {
  background: transparent !important;
  color: #f8fafc !important;
  border: none !important;
  padding: 0;
  margin-right: 8px;
  font-size: 11px;
  font-weight: 500;
}
.hero-meta .chips {
  margin-top: 6px;
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}
.hero-meta .chip {
  background: rgba(2, 6, 23, 0.8);
  color: #f1f5f9;
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 8px;
  padding: 2px 7px;
  font-size: 10px;
  font-weight: 600;
}

/* 个人中心收藏：在原先 1/3 基础上再放大 1/2（线性约首页大卡的 1/2） */
.hero-card.hero-card--compact {
  max-width: 90px;
  border-radius: 8px;
  box-shadow: 0 6px 15px rgba(2, 6, 23, 0.32);
}
.hero-card.hero-card--compact .hero-name {
  margin-top: -32px;
  font-size: 8px;
  font-weight: 700;
  line-height: 1.2;
  padding: 0 6px;
  text-shadow: 0 3px 8px rgba(0, 0, 0, 0.55);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.hero-card.hero-card--compact .hero-meta {
  padding: 3px 6px 6px;
}
.hero-card.hero-card--compact .hero-meta .stat {
  margin-right: 5px;
  font-size: 6px;
  line-height: 1.2;
}
.hero-card.hero-card--compact .hero-meta .chips {
  margin-top: 3px;
  gap: 3px;
}
.hero-card.hero-card--compact .hero-meta .chip {
  border-radius: 5px;
  padding: 1px 3px;
  font-size: 6px;
  font-weight: 600;
  line-height: 1.3;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>

