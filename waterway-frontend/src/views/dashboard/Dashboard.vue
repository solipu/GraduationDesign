<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <div class="stat-grid">
      <div class="stat-card" v-for="stat in stats" :key="stat.key" @click="handleStatClick(stat.key)">
        <div class="stat-icon" :style="{ background: stat.gradient }">
          <i :class="stat.icon"></i>
        </div>
        <div class="stat-body">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
        <div class="stat-decoration">
          <div class="stat-line"></div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="chart-grid">
      <div class="ww-card chart-card">
        <div class="card-title-bar">
          <span class="bar-dot"></span>
          光学数据 · 场景分布
        </div>
        <v-chart class="chart" :option="opticalSceneOption" autoresize />
      </div>

      <div class="ww-card chart-card">
        <div class="card-title-bar">
          <span class="bar-dot bar-dot--green"></span>
          声学数据 · 类型分布
        </div>
        <v-chart class="chart" :option="acousticTypeOption" autoresize />
      </div>

      <div class="ww-card chart-card chart-card--wide">
        <div class="card-title-bar">
          <span class="bar-dot bar-dot--orange"></span>
          分析结果 · 类型统计
        </div>
        <v-chart class="chart" :option="analysisOption" autoresize />
      </div>
    </div>
  </div>
</template>

<script>
import { analysisApi, opticalApi, acousticApi } from '@/api'

export default {
  name: 'Dashboard',
  data() {
    return {
      stats: [
        {
          key: 'opticalCount', label: '光学数据', icon: 'el-icon-camera', value: '-',
          gradient: 'linear-gradient(135deg,#0D6EFD,#0A58CA)'
        },
        {
          key: 'acousticCount', label: '声学数据', icon: 'el-icon-headset', value: '-',
          gradient: 'linear-gradient(135deg,#00C896,#009D77)'
        },
        {
          key: 'sceneCount', label: '场景总数', icon: 'el-icon-location', value: '-',
          gradient: 'linear-gradient(135deg,#FF6B2B,#E55A1F)'
        },
        {
          key: 'analysisCount', label: '分析结果', icon: 'el-icon-data-line', value: '-',
          gradient: 'linear-gradient(135deg,#FFB830,#E5A520)'
        }
      ],
      opticalByScene: [],
      acousticByType: [],
      analysisByType: []
    }
  },
  computed: {
    opticalSceneOption() {
      return {
        backgroundColor: 'transparent',
        tooltip: {trigger: 'axis', backgroundColor: '#162035', borderColor: '#1E3A5F', textStyle: {color: '#E8F0FE'}},
        grid: {top: 20, right: 20, bottom: 40, left: 60},
        xAxis: {
          type: 'category', data: this.opticalByScene.map(d => d.sceneName || '未知'),
          axisLabel: {color: '#8BA0C4', fontSize: 11}, axisLine: {lineStyle: {color: '#1E3A5F'}}
        },
        yAxis: {type: 'value', axisLabel: {color: '#8BA0C4'}, splitLine: {lineStyle: {color: '#1E2D47'}}},
        series: [{
          type: 'bar', data: this.opticalByScene.map(d => d.count),
          itemStyle: {
            color: {
              type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
              colorStops: [{offset: 0, color: '#4C97FF'}, {offset: 1, color: '#0D6EFD'}]
            }
          },
          barMaxWidth: 50, barBorderRadius: [4, 4, 0, 0]
        }]
      }
    },
    acousticTypeOption() {
      return {
        backgroundColor: 'transparent',
        tooltip: {trigger: 'item', backgroundColor: '#162035', borderColor: '#1E3A5F', textStyle: {color: '#E8F0FE'}},
        legend: {bottom: 0, textStyle: {color: '#8BA0C4', fontSize: 11}},
        series: [{
          type: 'pie', radius: ['40%', '70%'], center: ['50%', '45%'],
          data: this.acousticByType.map(d => ({
            name: d.type || '未知', value: d.count
          })),
          itemStyle: {borderColor: '#111B2E', borderWidth: 2},
          label: {color: '#E8F0FE', fontSize: 12}
        }]
      }
    },
    analysisOption() {
      return {
        backgroundColor: 'transparent',
        tooltip: {trigger: 'axis', backgroundColor: '#162035', borderColor: '#1E3A5F', textStyle: {color: '#E8F0FE'}},
        grid: {top: 20, right: 30, bottom: 40, left: 80},
        xAxis: {type: 'value', axisLabel: {color: '#8BA0C4'}, splitLine: {lineStyle: {color: '#1E2D47'}}},
        yAxis: {
          type: 'category', data: this.analysisByType.map(d => d.type || '未知'),
          axisLabel: {color: '#8BA0C4'}, axisLine: {lineStyle: {color: '#1E3A5F'}}
        },
        series: [{
          type: 'bar', data: this.analysisByType.map(d => d.count),
          itemStyle: {
            color: {
              type: 'linear', x: 0, y: 0, x2: 1, y2: 0,
              colorStops: [{offset: 0, color: '#E55A1F'}, {offset: 1, color: '#FF8C55'}]
            }
          },
          barMaxWidth: 30, barBorderRadius: [0, 4, 4, 0]
        }]
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      // 单独捕获每个请求，失败只显示空数据，不触发跳登录
      const safe = (p) => p.catch(() => ({data: null}))

      const [dash, optStat, acStat, anStat] = await Promise.all([
        safe(analysisApi.dashboard()),
        safe(opticalApi.statistics()),
        safe(acousticApi.statistics()),
        safe(analysisApi.statistics())
      ])

      if (dash.data) {
        const d = dash.data
        this.stats[0].value = d.opticalCount || 0
        this.stats[1].value = d.acousticCount || 0
        this.stats[2].value = d.sceneCount || 0
        this.stats[3].value = d.analysisCount || 0
      }
      this.opticalByScene = optStat.data?.byScene || []
      this.acousticByType = acStat.data?.byType || []
      this.analysisByType = anStat.data || []
    },
    handleStatClick(key) {
      const routeMap = {
        opticalCount: '/optical',
        acousticCount: '/acoustic',
        sceneCount: '/scene',
        analysisCount: '/analysis'
      }
      const target = routeMap[key]
      if (target) {
        this.$router.push(target)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard { display: flex; flex-direction: column; gap: 24px; }

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;

  @media (max-width: 1200px) { grid-template-columns: repeat(2, 1fr); }
}

.stat-card {
  background: $bg-card;
  border: 1px solid $bg-border;
  border-radius: $radius-lg;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  position: relative;
  overflow: hidden;
  transition: $transition;
  cursor: pointer;

  &:hover {
    border-color: $border-light;
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba($primary, 0.2);

    .stat-icon {
      transform: scale(1.1);
    }
  }
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: $radius-md;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
  flex-shrink: 0;
}

.stat-value {
  font-family: $font-display;
  font-size: 32px;
  font-weight: 700;
  color: $text-primary;
  line-height: 1;
}

.stat-label {
  font-size: 12px;
  color: $text-muted;
  margin-top: 4px;
  letter-spacing: 0.05em;
}

.stat-decoration {
  position: absolute;
  right: 0;
  top: 0;
  bottom: 0;
  width: 4px;
}

.stat-line {
  width: 100%;
  height: 100%;
  background: linear-gradient(to bottom, transparent, rgba(255,255,255,0.1), transparent);
}

.chart-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  grid-template-rows: auto auto;
  gap: 16px;

  @media (max-width: 1200px) {
    grid-template-columns: 1fr;
  }
}

.chart-card {
  .card-title-bar {
    display: flex;
    align-items: center;
    gap: 8px;
    font-family: $font-display;
    font-size: 14px;
    font-weight: 500;
    color: $text-secondary;
    letter-spacing: 0.05em;
    margin-bottom: 16px;
  }

  &--wide { grid-column: 1 / -1; }
}

.bar-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: $primary;
  flex-shrink: 0;

  &--green { background: $success; }
  &--orange { background: $accent; }
}

.chart { height: 280px; }
</style>