<template>
  <div class="home-page">
    <div class="hero-carousel-wrap" v-if="banners.length">
      <el-carousel :interval="4500" arrow="always" height="360px" trigger="click">
        <el-carousel-item v-for="b in banners" :key="b.id">
          <div
            class="banner"
            :class="{ 'banner--clickable': bannerClickable(b) }"
            :role="bannerClickable(b) ? 'button' : null"
            :tabindex="bannerClickable(b) ? 0 : undefined"
            @click="onBannerClick(b)"
            @keydown.enter.prevent="onBannerClick(b)"
            @keydown.space.prevent="onBannerClick(b)"
          >
            <img class="banner-img" :src="bannerSrc(b.imageUrl)" :alt="b.title" />
            <div class="banner-mask"></div>
            <div class="banner-content">
              <div class="banner-kicker">Push Games</div>
              <div class="banner-title">{{ b.title || '精选轮播推荐' }}</div>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <div class="section">
      <div class="section-title tabs">
        <span
          class="tab-item"
          :class="{ active: activeTab === 'featured' }"
          @click="activeTab = 'featured'"
        >
          精选推荐
        </span>
        <span
          class="tab-item"
          :class="{ active: activeTab === 'hot' }"
          @click="activeTab = 'hot'"
        >
          热门游戏
        </span>
      </div>
      <div class="section-sub" v-if="activeTab === 'featured'">未登录：后台「热门」优先；登录后：热门 20% + 上新 20% + 标签匹配 60%</div>
      <div class="section-sub" v-else>当前展示热门游戏</div>

      <div class="grid">
        <GameCard v-for="g in displayGames" :key="g.id" :game="g" variant="home-hero" />
      </div>
      <div v-if="displayGames.length === 0" class="empty">暂无游戏数据</div>
    </div>
  </div>
</template>

<script>
import { apiBanners, apiRecommendGames } from '../api'
import GameCard from '../components/GameCard.vue'

export default {
  name: 'Home',
  components: { GameCard },
  data() {
    return {
      banners: [],
      featuredGames: [],
      hotGames: [],
      activeTab: 'featured'
    }
  },
  computed: {
    displayGames() {
      return this.activeTab === 'hot' ? this.hotGames : this.featuredGames
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      const bannersRes = await apiBanners()
      if (bannersRes.code === 0) this.banners = bannersRes.data || []

      const recRes = await apiRecommendGames({ limit: 12 })
      if (recRes.code === 0) {
        this.featuredGames = recRes.data || []
        const hot = this.featuredGames.filter(g => Number(g.isHot) === 1)
        this.hotGames = hot.length ? hot : this.featuredGames.slice(0, 12)
      }
    },
    bannerSrc(url) {
      const u = url ? String(url) : ''
      if (!u) return ''
      if (/^https?:\/\//i.test(u)) return u
      const filename = u.split('/').pop()
      return `http://localhost:8080/api/uploads/covers/${filename}`
    },
    bannerClickable(b) {
      if (!b) return false
      const t = String(b.bannerType || '').toUpperCase()
      if (t === 'GAME' && b.gameId != null) return true
      if (t === 'URL' && b.linkUrl) return true
      if (b.gameId != null) return true
      return Boolean(b.linkUrl)
    },
    onBannerClick(b) {
      if (!this.bannerClickable(b)) return
      const t = String(b.bannerType || '').toUpperCase()
      if (t === 'GAME' && b.gameId != null) {
        this.$router.push({ name: 'gameDetail', params: { id: String(b.gameId) } })
        return
      }
      if (t === 'URL' && b.linkUrl) {
        window.open(String(b.linkUrl), '_blank', 'noopener,noreferrer')
        return
      }
      if (b.gameId != null) {
        this.$router.push({ name: 'gameDetail', params: { id: String(b.gameId) } })
        return
      }
      if (b.linkUrl) window.open(String(b.linkUrl), '_blank', 'noopener,noreferrer')
    }
  }
}
</script>

<style scoped>
.section {
  padding: 14px;
  background: rgba(229, 221, 204, 0.22);
  backdrop-filter: blur(2px);
  margin: 14px auto;
  max-width: 1120px;
  border-radius: 14px;
  border: 1px solid rgba(176, 128, 72, 0.28);
  box-shadow: 0 10px 24px rgba(72, 42, 16, 0.16);
}
.section-title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 6px;
}
.tabs {
  display: flex;
  align-items: center;
  gap: 24px;
}
.tab-item {
  cursor: pointer;
  font-weight: 500;
  color: #666;
}
.tab-item.active {
  font-weight: 700;
  color: #222;
}
.section-sub {
  color: #999;
  font-size: 12px;
  margin-bottom: 16px;
}
.grid {
  margin-top: 8px;
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  column-gap: 10px;
  row-gap: 26px;
  background: rgba(224, 211, 188, 0.28);
  border-radius: 14px;
  padding: 14px;
  border: 1px solid rgba(176, 128, 72, 0.25);
  box-shadow:
    inset 0 1px 0 rgba(255, 248, 233, 0.55),
    inset 0 -18px 30px rgba(120, 78, 36, 0.08),
    0 10px 22px rgba(72, 42, 16, 0.14);
}
.empty {
  color: #999;
  padding: 10px 0;
}
.banner {
  width: 100%;
  height: 360px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #111827;
  position: relative;
}
.banner--clickable {
  cursor: pointer;
}
.banner-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transform: scale(1.02);
  transition: transform 0.8s ease;
}
.banner:hover .banner-img {
  transform: scale(1.06);
}
.hero-carousel-wrap {
  margin: 16px auto 10px;
  max-width: 1200px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 14px 35px rgba(31, 41, 55, 0.25);
  position: relative;
  z-index: 2;
  border: 1px solid rgba(148, 163, 184, 0.25);
}
.hero-carousel-wrap::after {
  content: '';
  position: absolute;
  inset: 0;
  pointer-events: none;
  box-shadow: inset 0 0 40px rgba(2, 6, 23, 0.28);
}
.home-page {
  min-height: 100%;
  background: transparent;
  padding-top: 8px;
}
.home-page::before {
  content: '';
  display: block;
  height: 1px;
}
.banner-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    90deg,
    rgba(17, 24, 39, 0.75) 0%,
    rgba(17, 24, 39, 0.35) 45%,
    rgba(17, 24, 39, 0.1) 100%
  );
}
.banner-content {
  position: absolute;
  left: 34px;
  bottom: 30px;
  color: #fff;
  z-index: 2;
}
.banner-kicker {
  display: inline-block;
  margin-bottom: 8px;
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(59, 130, 246, 0.85);
  font-size: 12px;
  letter-spacing: 0.5px;
}
.banner-title {
  font-size: 34px;
  line-height: 1.25;
  font-weight: 800;
  letter-spacing: 0.5px;
  -webkit-text-stroke: 0.4px rgba(15, 23, 42, 0.45);
  text-shadow: 0 6px 16px rgba(0, 0, 0, 0.42);
}
</style>

