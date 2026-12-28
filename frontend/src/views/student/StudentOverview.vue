<template>
  <div class="page" v-loading="loading">
    <!-- 学生信息横幅 -->
    <section class="hero" v-if="ov">
      <div class="hero-left">
        <div class="avatar">{{ (ov.name || '同').slice(0, 1) }}</div>
        <div class="hl-info">
          <div class="hl-name">
            {{ ov.name }}
            <span class="hl-pill">{{ ov.gender }}</span>
            <span class="hl-pill">{{ ov.status }}</span>
          </div>
          <div class="hl-sub">{{ ov.studentNo }} · {{ ov.className }} · {{ ov.majorName }} · {{ ov.deptName }}</div>
        </div>
      </div>
      <div class="hero-metrics">
        <div class="hm">
          <div class="hm-label">平均学分绩点 GPA</div>
          <div class="hm-value accent">{{ fmtNum(ov.gpa, 2) }}</div>
        </div>
        <div class="hm">
          <div class="hm-label">加权平均分</div>
          <div class="hm-value">{{ fmtNum(ov.weightedAvg, 2) }}<small>分</small></div>
        </div>
        <div class="hm">
          <div class="hm-label">班级排名</div>
          <div class="hm-value">{{ ov.classRank }}<small>/ {{ ov.classTotal }}</small></div>
        </div>
        <div class="hm">
          <div class="hm-label">专业排名</div>
          <div class="hm-value">{{ ov.majorRank }}<small>/ {{ ov.majorTotal }}</small></div>
        </div>
      </div>
      <div class="hero-globe"></div>
    </section>

    <!-- 指标卡片 -->
    <div class="stat-grid">
      <StatCard label="已修课程" :value="ov?.courseCount ?? '—'" suffix="门" icon="Notebook" tone="blue" hint="已发布成绩的课程门数" />
      <StatCard label="通过课程" :value="ov?.passedCourseCount ?? '—'" suffix="门" icon="CircleCheck" tone="green" hint="总评成绩 ≥ 60 分" />
      <StatCard label="不及格课程" :value="ov?.failCount ?? '—'" suffix="门" icon="WarningFilled" :tone="ov?.failCount > 0 ? 'rose' : 'teal'" :hint="ov?.failCount > 0 ? '请关注不及格课程与补考安排' : '全部课程均已通过'" />
      <StatCard label="已获学分" :value="fmtScore(ov?.earnedCredits)" suffix="学分" icon="Collection" tone="violet" :hint="`已修课程总学分 ${fmtScore(ov?.totalCredits)}`" />
    </div>

    <!-- 图表 -->
    <div class="grid-2">
      <div class="card">
        <div class="card-title">
          <span class="t">学期成绩趋势</span>
          <span class="muted" style="font-weight: 400; font-size: 12.5px">柱状为加权平均分，折线为平均学分绩点</span>
        </div>
        <ChartBox v-if="trendOption" :option="trendOption" height="300px" />
        <el-empty v-else description="暂无已发布成绩，成绩发布后将展示学期趋势" :image-size="70" />
      </div>
      <div class="card">
        <div class="card-title">
          <span class="t">成绩等级分布</span>
        </div>
        <ChartBox v-if="distOption" :option="distOption" height="300px" />
        <el-empty v-else description="暂无成绩分布数据" :image-size="70" />
      </div>
    </div>

    <!-- 学期概览与公告 -->
    <div class="grid-2-1">
      <div class="card">
        <div class="card-title">
          <span class="t">各学期学业概览</span>
          <el-button link type="primary" @click="router.push('/student/grades')">查看全部成绩</el-button>
        </div>
        <el-table v-if="ov?.trend?.length" :data="ov.trend" stripe style="width: 100%">
          <el-table-column prop="semesterName" label="学期" min-width="170" />
          <el-table-column prop="courseCount" label="课程数" width="80" align="center" />
          <el-table-column label="加权平均分" width="110" align="center">
            <template #default="{ row }"><span class="num" style="font-weight: 600">{{ fmtNum(row.weightedAvg, 2) }}</span></template>
          </el-table-column>
          <el-table-column label="GPA" width="90" align="center">
            <template #default="{ row }"><span class="num" style="font-weight: 700; color: var(--c-primary)">{{ fmtNum(row.gpa, 2) }}</span></template>
          </el-table-column>
          <el-table-column label="获得 / 总学分" width="120" align="center">
            <template #default="{ row }"><span class="num">{{ fmtScore(row.earnedCredits) }} / {{ fmtScore(row.totalCredits) }}</span></template>
          </el-table-column>
          <el-table-column label="不及格" width="84" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.failCount > 0" type="danger" effect="light" size="small" round>{{ row.failCount }} 门</el-tag>
              <span v-else class="muted">无</span>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="暂无学期成绩数据" :image-size="70" />
      </div>

      <div class="card">
        <div class="card-title">
          <span class="t">通知公告</span>
          <el-button link type="primary" @click="router.push('/student/notices')">更多</el-button>
        </div>
        <div v-if="notices.length" class="nt-list">
          <div v-for="n in notices" :key="n.id" class="nt-item" @click="router.push('/student/notices')">
            <div class="nt-top">
              <span class="nt-title">{{ n.title }}</span>
              <el-tag v-if="n.isTop === 1" type="danger" effect="light" size="small" round>置顶</el-tag>
            </div>
            <p class="nt-content">{{ n.content }}</p>
            <div class="nt-date">{{ fmtTime(n.createTime) }} · {{ n.publisherName || '教务处' }}</div>
          </div>
        </div>
        <el-empty v-else description="暂无公告" :image-size="70" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import StatCard from '../../components/StatCard.vue'
import ChartBox from '../../components/ChartBox.vue'
import { studentOverview, pageNotices } from '../../api'
import { fmtNum, fmtScore, fmtTime, distToArray } from '../../utils/format'

const router = useRouter()
const loading = ref(true)
const ov = ref(null)
const notices = ref([])

const trendOption = computed(() => {
  const trend = ov.value?.trend || []
  if (!trend.length) return null
  const names = trend.map((t) => t.semesterName.replace('学年', '\n').replace('学期', '学期'))
  return {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(20,32,60,.92)',
      borderWidth: 0,
      textStyle: { color: '#fff', fontSize: 12 },
      formatter: (params) => {
        const item = trend[params[0].dataIndex]
        return `<b>${item.semesterName}</b><br/>加权平均分：<b>${fmtNum(item.weightedAvg, 2)}</b> 分<br/>平均绩点：<b>${fmtNum(item.gpa, 2)}</b><br/>课程数：${item.courseCount} 门　获得学分：${fmtScore(item.earnedCredits)}<br/>不及格：${item.failCount} 门`
      }
    },
    legend: { top: 0, right: 6, itemWidth: 12, itemHeight: 8, textStyle: { color: '#5b667c', fontSize: 12 } },
    grid: { left: 8, right: 8, top: 38, bottom: 8, containLabel: true },
    xAxis: {
      type: 'category',
      data: names,
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#dfe5f0' } },
      axisLabel: { color: '#5b667c', fontSize: 11.5, lineHeight: 15 }
    },
    yAxis: [
      {
        type: 'value',
        name: '平均分',
        min: 0,
        max: 100,
        nameTextStyle: { color: '#9aa4b8', fontSize: 11, padding: [0, 0, 0, 10] },
        splitLine: { lineStyle: { color: '#eef1f7', type: 'dashed' } },
        axisLabel: { color: '#9aa4b8', fontSize: 11 }
      },
      {
        type: 'value',
        name: 'GPA',
        min: 0,
        max: 4,
        interval: 1,
        nameTextStyle: { color: '#9aa4b8', fontSize: 11, padding: [0, 10, 0, 0] },
        splitLine: { show: false },
        axisLabel: { color: '#9aa4b8', fontSize: 11 }
      }
    ],
    series: [
      {
        name: '加权平均分',
        type: 'bar',
        barMaxWidth: 34,
        data: trend.map((t) => Number(t.weightedAvg)),
        itemStyle: {
          borderRadius: [7, 7, 0, 0],
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: '#6b90f7' },
              { offset: 1, color: '#3d6df2' }
            ]
          }
        },
        label: { show: true, position: 'insideTop', distance: 26, color: '#fff', fontWeight: 600, fontSize: 12, formatter: (p) => fmtNum(p.value, 1) }
      },
      {
        name: '平均绩点',
        type: 'line',
        yAxisIndex: 1,
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        data: trend.map((t) => Number(t.gpa)),
        lineStyle: { width: 3, color: '#f59e0b' },
        itemStyle: { color: '#f59e0b', borderColor: '#fff', borderWidth: 2 },
        label: { show: true, position: 'bottom', color: '#b45309', fontWeight: 600, fontSize: 11.5, formatter: (p) => Number(p.value).toFixed(2) }
      }
    ]
  }
})

const distOption = computed(() => {
  const d = ov.value?.distribution
  if (!d || !Object.values(d).some((v) => v > 0)) return null
  return {
    tooltip: { trigger: 'item', backgroundColor: 'rgba(20,32,60,.92)', borderWidth: 0, textStyle: { color: '#fff', fontSize: 12 }, formatter: '{b}：{c} 门（{d}%）' },
    legend: { bottom: 0, icon: 'circle', itemWidth: 8, itemHeight: 8, itemGap: 12, textStyle: { color: '#5b667c', fontSize: 12 } },
    series: [
      {
        type: 'pie',
        radius: ['48%', '72%'],
        center: ['50%', '44%'],
        itemStyle: { borderColor: '#fff', borderWidth: 3, borderRadius: 6 },
        label: { show: false },
        emphasis: { scale: true, scaleSize: 5, label: { show: true, formatter: '{b}\n{c} 门', fontSize: 13, fontWeight: 600, color: '#1b2436' } },
        data: distToArray(d)
      }
    ]
  }
})

onMounted(async () => {
  loading.value = true
  try {
    const [o, n] = await Promise.all([studentOverview(), pageNotices({ page: 1, size: 3 })])
    ov.value = o.data
    notices.value = n.data.records || []
  } catch (e) {
    // 忽略
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.hero {
  position: relative;
  overflow: hidden;
  border-radius: 16px;
  padding: 22px 26px;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  flex-wrap: wrap;
  background: linear-gradient(118deg, #14265a 0%, #2346ad 52%, #4a6ef5 100%);
  box-shadow: 0 14px 30px rgba(27, 58, 160, 0.25);
}
.hero-globe {
  position: absolute;
  left: 38%;
  top: -120px;
  width: 280px;
  height: 280px;
  border-radius: 50%;
  background: radial-gradient(circle at 35% 35%, rgba(255, 255, 255, 0.14), rgba(255, 255, 255, 0) 68%);
  pointer-events: none;
}
.hero-left {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 0;
}
.avatar {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.28);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 800;
  flex-shrink: 0;
}
.hl-name {
  font-size: 22px;
  font-weight: 800;
  letter-spacing: 0.5px;
  display: flex;
  align-items: center;
  gap: 7px;
  flex-wrap: wrap;
  margin-bottom: 6px;
}
.hl-pill {
  font-size: 11.5px;
  font-weight: 500;
  padding: 2px 9px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.16);
  letter-spacing: 0;
}
.hl-sub {
  font-size: 13px;
  color: rgba(226, 234, 255, 0.82);
}
.hero-metrics {
  position: relative;
  z-index: 1;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
.hm {
  min-width: 108px;
  padding: 10px 14px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.11);
  border: 1px solid rgba(255, 255, 255, 0.17);
}
.hm-label {
  font-size: 12px;
  color: rgba(226, 234, 255, 0.8);
  margin-bottom: 3px;
  white-space: nowrap;
}
.hm-value {
  font-size: 26px;
  font-weight: 800;
  line-height: 1.15;
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}
.hm-value.accent {
  color: #ffd166;
}
.hm-value small {
  font-size: 12.5px;
  font-weight: 500;
  color: rgba(226, 234, 255, 0.75);
  margin-left: 2px;
}

.nt-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.nt-item {
  padding: 10px 8px;
  border-radius: 10px;
  cursor: pointer;
  transition: background 0.15s ease;
}
.nt-item:hover {
  background: #f6f8fd;
}
.nt-top {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 5px;
}
.nt-title {
  font-weight: 600;
  color: var(--c-ink);
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.nt-content {
  margin: 0 0 6px;
  font-size: 12.8px;
  line-height: 1.7;
  color: #68738a;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.nt-date {
  font-size: 12px;
  color: #9aa4b8;
}

@media (max-width: 700px) {
  .hero {
    padding: 18px 16px;
  }
  .hero-globe {
    display: none;
  }
  .hero-metrics {
    width: 100%;
    display: grid;
    grid-template-columns: 1fr 1fr;
  }
  .hm-value {
    font-size: 22px;
  }
}
</style>