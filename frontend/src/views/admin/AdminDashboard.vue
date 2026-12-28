<template>
  <div class="page" v-loading="loading">
    <!-- 顶部横幅 -->
    <section class="hero">
      <div class="hero-left">
        <div class="hero-eyebrow">教务总览</div>
        <h2>教务数据看板</h2>
        <p>
          <template v-if="data">
            {{ data.semesterName || '全部学期' }} · 共 {{ data.offeringCount }} 个教学班，已发布 {{ data.publishedGradeCount }} 条成绩记录
          </template>
          <template v-else>正在加载学期数据…</template>
        </p>
      </div>
      <div class="hero-right">
        <div class="hero-pending" :class="{ zero: !pending }">
          <div class="hp-label">待审核教学班</div>
          <div class="hp-num">{{ pending }}</div>
        </div>
        <el-button class="hero-btn" round @click="router.push('/admin/review')">
          {{ pending > 0 ? '立即审核' : '查看审核记录' }}
          <el-icon class="el-icon--right"><ArrowRight /></el-icon>
        </el-button>
      </div>
      <div class="hero-globe"></div>
    </section>

    <!-- 筛选 -->
    <div class="filter-bar card">
      <div class="fb-left">
        <el-icon><Calendar /></el-icon>
        <span class="fb-label">统计范围</span>
        <el-select v-model="semesterId" style="width: 284px" @change="load">
          <el-option :value="0" label="全部学期（累计）" />
          <el-option v-for="s in semesters" :key="s.id" :value="s.id" :label="s.name + (s.isCurrent === 1 ? '（当前学期）' : '')" />
        </el-select>
      </div>
      <div class="fb-right">
        <el-button :icon="Refresh" circle @click="load" />
      </div>
    </div>

    <!-- 核心指标 -->
    <div class="stat-grid">
      <StatCard label="在册学生" :value="data?.studentCount ?? '—'" suffix="人" icon="User" tone="blue" :hint="`${data?.majorCount ?? 0} 个专业 · ${data?.classCount ?? 0} 个班级`" />
      <StatCard label="专任教师" :value="data?.teacherCount ?? '—'" suffix="人" icon="Avatar" tone="teal" hint="承担课程教学任务" />
      <StatCard label="开设课程" :value="data?.courseCount ?? '—'" suffix="门" icon="Notebook" tone="violet" hint="覆盖 5 个二级学院" />
      <StatCard label="教学班数量" :value="data?.offeringCount ?? '—'" suffix="个" icon="Grid" tone="amber" :hint="data?.semesterName || '所选学期'" />
    </div>

    <div class="stat-grid">
      <StatCard label="已发布成绩记录" :value="data?.publishedGradeCount ?? '—'" suffix="条" icon="DocumentChecked" tone="green" hint="仅统计已审核发布成绩" />
      <StatCard label="成绩平均分" :value="fmtScore(data?.avgScore)" suffix="分" icon="TrendCharts" tone="blue" hint="已发布成绩总评均值" />
      <StatCard label="及格率" :value="data?.passRate != null ? fmtNum(data.passRate, 1) : '—'" suffix="%" icon="CircleCheck" tone="cyan" hint="总评 ≥ 60 分占比" />
      <StatCard label="优秀率" :value="data?.excellentRate != null ? fmtNum(data.excellentRate, 1) : '—'" suffix="%" icon="Medal" tone="amber" hint="总评 ≥ 90 分占比" />
    </div>

    <!-- 学院与分布 -->
    <div class="grid-2-1">
      <div class="card">
        <div class="card-title">
          <span class="t">各学院成绩概况</span>
          <span class="muted" style="font-weight: 400; font-size: 12.5px">已发布成绩平均分（满分 100）</span>
        </div>
        <ChartBox v-if="deptOption" :option="deptOption" height="290px" />
        <el-empty v-else description="所选范围内暂无已发布成绩" :image-size="70" />
      </div>
      <div class="card">
        <div class="card-title">
          <span class="t">成绩等级分布</span>
        </div>
        <ChartBox v-if="distOption" :option="distOption" height="290px" />
        <el-empty v-else description="暂无成绩分布数据" :image-size="70" />
      </div>
    </div>

    <!-- 班级均分与教学班进度 -->
    <div class="grid-2-1">
      <div class="card">
        <div class="card-title">
          <span class="t">班级平均分 TOP 10</span>
          <span class="muted" style="font-weight: 400; font-size: 12.5px">按已发布成绩总评均值排序</span>
        </div>
        <ChartBox v-if="classOption" :option="classOption" height="300px" />
        <el-empty v-else description="暂无班级成绩数据" :image-size="70" />
      </div>

      <div class="card">
        <div class="card-title">
          <span class="t">教学班成绩进度</span>
          <el-button link type="primary" @click="router.push('/admin/offerings')">全部教学班</el-button>
        </div>
        <div v-if="data?.offerings?.length" class="progress-list">
          <div v-for="o in data.offerings" :key="o.id" class="pl-item" @click="router.push(`/admin/offering/${o.id}`)">
            <div class="pl-top">
              <span class="pl-name">{{ o.courseName }}</span>
              <el-tag :type="statusMeta(o.gradeStatus).type" size="small" effect="light" round>{{ statusMeta(o.gradeStatus).label }}</el-tag>
            </div>
            <div class="pl-mid">
              <span class="muted">{{ o.teacherName }} · {{ o.location || '待定教室' }}</span>
              <span class="pl-count"><b>{{ o.gradedCount || 0 }}</b> / {{ o.enrolledCount || 0 }} 人</span>
            </div>
            <el-progress
              :percentage="progress(o)"
              :stroke-width="6"
              :show-text="false"
              :color="statusMeta(o.gradeStatus).color"
            />
          </div>
        </div>
        <el-empty v-else description="所选学期暂无教学班" :image-size="70" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Calendar, Refresh, ArrowRight } from '@element-plus/icons-vue'
import StatCard from '../../components/StatCard.vue'
import ChartBox from '../../components/ChartBox.vue'
import { adminDashboard, listSemesters } from '../../api'
import { fmtNum, fmtScore, GRADE_STATUS, distToArray } from '../../utils/format'

const router = useRouter()
const loading = ref(true)
const data = ref(null)
const semesters = ref([])
const semesterId = ref(0)

const pending = computed(() => data.value?.pendingReviewCount || 0)

function statusMeta(status) {
  const map = {
    DRAFT: { type: 'info', color: '#9aa6bc' },
    SUBMITTED: { type: 'warning', color: '#f59e0b' },
    PUBLISHED: { type: 'success', color: '#22b573' },
    REJECTED: { type: 'danger', color: '#ef4444' }
  }
  return { ...(GRADE_STATUS[status] || { label: '未知', type: 'info' }), color: (map[status] || {}).color || '#9aa6bc' }
}

function progress(o) {
  const total = o.enrolledCount || 0
  const graded = o.gradedCount || 0
  if (!total) return 0
  return Math.min(100, Math.round((graded / total) * 100))
}

const deptOption = computed(() => {
  const list = data.value?.deptStats || []
  if (!list.length) return null
  const sorted = [...list].sort((a, b) => Number(a.avgScore) - Number(b.avgScore))
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(20,32,60,.92)',
      borderWidth: 0,
      textStyle: { color: '#fff', fontSize: 12 },
      formatter: (params) => {
        const item = sorted[params[0].dataIndex]
        return `<b>${item.deptName}</b><br/>平均分：<b>${fmtScore(item.avgScore)}</b> 分<br/>及格率：${fmtNum(item.passRate, 1)}%　优秀率：${fmtNum(item.excellentRate, 1)}%<br/>成绩记录：${item.gradeCount} 条`
      }
    },
    grid: { left: 8, right: 46, top: 8, bottom: 8, containLabel: true },
    xAxis: {
      type: 'value',
      max: 100,
      splitLine: { lineStyle: { color: '#eef1f7', type: 'dashed' } },
      axisLabel: { color: '#9aa4b8', fontSize: 11 },
      axisLine: { show: false },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'category',
      data: sorted.map((d) => d.deptName),
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#4a566e', fontSize: 12, margin: 12 }
    },
    series: [
      {
        type: 'bar',
        data: sorted.map((d) => Number(d.avgScore)),
        barWidth: 13,
        itemStyle: {
          borderRadius: [0, 7, 7, 0],
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 1,
            y2: 0,
            colorStops: [
              { offset: 0, color: '#8fb0ff' },
              { offset: 1, color: '#3d6df2' }
            ]
          }
        },
        label: { show: true, position: 'right', color: '#2b3a55', fontWeight: 600, fontSize: 12, formatter: (p) => fmtScore(p.value) }
      }
    ]
  }
})

const distOption = computed(() => {
  const d = data.value?.distribution
  if (!d) return null
  const total = Object.values(d).reduce((a, b) => a + (b || 0), 0)
  if (!total) return null
  return {
    tooltip: { trigger: 'item', backgroundColor: 'rgba(20,32,60,.92)', borderWidth: 0, textStyle: { color: '#fff', fontSize: 12 }, formatter: '{b}：{c} 人（{d}%）' },
    legend: { bottom: 0, icon: 'circle', itemWidth: 8, itemHeight: 8, itemGap: 12, textStyle: { color: '#5b667c', fontSize: 12 } },
    series: [
      {
        type: 'pie',
        radius: ['50%', '72%'],
        center: ['50%', '44%'],
        avoidLabelOverlap: true,
        itemStyle: { borderColor: '#fff', borderWidth: 3, borderRadius: 6 },
        label: { show: false },
        emphasis: { scale: true, scaleSize: 5, label: { show: true, formatter: '{b}\n{c} 人', fontSize: 13, fontWeight: 600, color: '#1b2436' } },
        data: distToArray(d)
      }
    ]
  }
})

const classOption = computed(() => {
  const list = data.value?.classStats || []
  if (!list.length) return null
  const top = [...list].sort((a, b) => Number(b.avgScore) - Number(a.avgScore)).slice(0, 10).reverse()
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(20,32,60,.92)',
      borderWidth: 0,
      textStyle: { color: '#fff', fontSize: 12 },
      formatter: (params) => {
        const item = top[params[0].dataIndex]
        return `<b>${item.className}</b>（${item.majorName}）<br/>平均分：<b>${fmtScore(item.avgScore)}</b> 分　及格率：${fmtNum(item.passRate, 1)}%<br/>参考人数：${item.studentCount} 人`
      }
    },
    grid: { left: 8, right: 44, top: 8, bottom: 8, containLabel: true },
    xAxis: {
      type: 'value',
      max: 100,
      splitLine: { lineStyle: { color: '#eef1f7', type: 'dashed' } },
      axisLabel: { color: '#9aa4b8', fontSize: 11 },
      axisLine: { show: false },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'category',
      data: top.map((d) => d.className),
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#4a566e', fontSize: 12, margin: 12 }
    },
    series: [
      {
        type: 'bar',
        data: top.map((d) => Number(d.avgScore)),
        barWidth: 12,
        itemStyle: {
          borderRadius: [0, 6, 6, 0],
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 1,
            y2: 0,
            colorStops: [
              { offset: 0, color: '#5fd6c8' },
              { offset: 1, color: '#12b5a5' }
            ]
          }
        },
        label: { show: true, position: 'right', color: '#2b3a55', fontWeight: 600, fontSize: 12, formatter: (p) => fmtScore(p.value) }
      }
    ]
  }
})

async function load() {
  loading.value = true
  try {
    const res = await adminDashboard({ semesterId: semesterId.value })
    data.value = res.data
  } catch (e) {
    // 忽略
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  try {
    const res = await listSemesters()
    semesters.value = res.data || []
    const cur = semesters.value.find((s) => s.isCurrent === 1) || semesters.value[0]
    semesterId.value = cur ? cur.id : 0
  } catch (e) {
    // 忽略
  }
  await load()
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
  gap: 18px;
  flex-wrap: wrap;
  background: linear-gradient(118deg, #14265a 0%, #2144a8 52%, #3d6df2 100%);
  box-shadow: 0 14px 30px rgba(27, 58, 160, 0.25);
}
.hero-globe {
  position: absolute;
  right: 180px;
  top: -90px;
  width: 260px;
  height: 260px;
  border-radius: 50%;
  background: radial-gradient(circle at 35% 35%, rgba(255, 255, 255, 0.16), rgba(255, 255, 255, 0) 68%);
  pointer-events: none;
}
.hero-eyebrow {
  font-size: 12px;
  letter-spacing: 2px;
  color: #a9c2ff;
  margin-bottom: 6px;
}
.hero-left h2 {
  margin: 0 0 8px;
  font-size: 23px;
  font-weight: 800;
  letter-spacing: 1px;
}
.hero-left p {
  margin: 0;
  font-size: 13px;
  color: rgba(226, 234, 255, 0.82);
}
.hero-right {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 16px;
}
.hero-pending {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 16px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.18);
}
.hero-pending .hp-label {
  font-size: 12.5px;
  color: rgba(226, 234, 255, 0.8);
}
.hero-pending .hp-num {
  font-size: 26px;
  font-weight: 800;
  color: #ffd166;
  line-height: 1;
  font-variant-numeric: tabular-nums;
}
.hero-pending.zero .hp-num {
  color: #7ef0c0;
  font-size: 20px;
}
.hero-btn {
  border: none;
  background: #fff;
  color: #2b55d4;
  font-weight: 600;
  padding: 0 18px;
  height: 38px;
}
.hero-btn:hover {
  background: #edf3ff;
  color: #2b55d4;
}

.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 18px;
  gap: 12px;
  flex-wrap: wrap;
}
.fb-left {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--c-muted);
  flex-wrap: wrap;
}
.fb-label {
  font-size: 13.5px;
  color: var(--c-text);
  font-weight: 500;
}

.progress-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
  max-height: 300px;
  overflow-y: auto;
  padding-right: 4px;
}
.pl-item {
  padding: 10px 10px 11px;
  border-radius: 10px;
  cursor: pointer;
  transition: background 0.15s ease;
}
.pl-item:hover {
  background: #f5f8ff;
}
.pl-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 4px;
}
.pl-name {
  font-weight: 600;
  color: var(--c-ink);
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.pl-mid {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12.5px;
  margin-bottom: 7px;
  gap: 8px;
}
.pl-count {
  color: var(--c-muted);
  white-space: nowrap;
}
.pl-count b {
  color: var(--c-ink);
  font-weight: 700;
}

@media (max-width: 640px) {
  .hero {
    padding: 18px 16px;
  }
  .hero-left h2 {
    font-size: 19px;
  }
  .hero-globe {
    display: none;
  }
  .hero-right {
    width: 100%;
    justify-content: space-between;
  }
}
</style>