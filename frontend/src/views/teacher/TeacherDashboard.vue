<template>
  <div class="page" v-loading="loading">
    <!-- 教师欢迎横幅 -->
    <section class="hero" v-if="data">
      <div class="hero-left">
        <div class="hero-eyebrow">{{ formatSemester(data.semesterName) }}</div>
        <h2>{{ greeting }}，{{ data.teacherName }}老师</h2>
        <p>{{ data.title }} · {{ data.deptName }} · 当前共有 {{ data.offeringCount }} 个教学班、{{ data.studentCount }} 人次学生</p>
      </div>
      <div class="hero-right">
        <div class="hero-chip" :class="{ alert: data.rejectedCount > 0 }">
          <div class="hc-label">已驳回</div>
          <div class="hc-num">{{ data.rejectedCount }}</div>
        </div>
        <div class="hero-chip">
          <div class="hc-label">待审核</div>
          <div class="hc-num warn">{{ data.submittedCount }}</div>
        </div>
        <div class="hero-chip">
          <div class="hc-label">待完善</div>
          <div class="hc-num">{{ data.draftCount }}</div>
        </div>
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

    <el-alert v-if="data?.rejectedCount > 0" type="error" show-icon :closable="false" class="reject-alert">
      <template #title>
        您有 <b>{{ data.rejectedCount }}</b> 个教学班的成绩被教务驳回，请查看驳回意见，修改后重新提交审核。
        <el-button type="danger" size="small" round style="margin-left: 10px" @click="router.push({ path: '/teacher/offerings', query: { gradeStatus: 'REJECTED' } })">前往处理</el-button>
      </template>
    </el-alert>

    <!-- 核心指标 -->
    <div class="stat-grid">
      <StatCard label="教学班数量" :value="data?.offeringCount ?? '—'" suffix="个" icon="Notebook" tone="blue" :hint="data?.semesterName || '所选学期'" />
      <StatCard label="授课学生" :value="data?.studentCount ?? '—'" suffix="人次" icon="UserFilled" tone="teal" hint="各教学班选课人数合计" />
      <StatCard label="已发布教学班" :value="data?.publishedCount ?? '—'" suffix="个" icon="CircleCheck" tone="green" hint="审核通过并对学生可见" />
      <StatCard label="待审核教学班" :value="data?.submittedCount ?? '—'" suffix="个" icon="Stamp" tone="amber" hint="已提交，等待教务审核" />
    </div>
    <div class="stat-grid">
      <StatCard label="待完善草稿" :value="data?.draftCount ?? '—'" suffix="个" icon="EditPen" tone="violet" hint="录入中或撤回重审的教学班" />
      <StatCard label="被驳回教学班" :value="data?.rejectedCount ?? '—'" suffix="个" icon="WarningFilled" :tone="data?.rejectedCount > 0 ? 'rose' : 'cyan'" hint="需按教务意见修改重提" />
      <StatCard label="已录成绩平均分" :value="fmtScore(data?.avgScore)" suffix="分" icon="TrendCharts" tone="blue" hint="所选范围内全部已录成绩" />
      <StatCard label="及格率" :value="data?.passRate != null ? fmtNum(data.passRate, 1) : '—'" suffix="%" icon="DataLine" tone="cyan" :hint="`优秀率 ${data?.excellentRate != null ? fmtNum(data.excellentRate, 1) + '%' : '—'}`" />
    </div>

    <!-- 图表 -->
    <div class="grid-2">
      <div class="card">
        <div class="card-title">
          <span class="t">教学班平均分对比</span>
          <span class="muted" style="font-weight: 400; font-size: 12.5px">仅统计已录入成绩</span>
        </div>
        <ChartBox v-if="avgOption" :option="avgOption" height="290px" />
        <el-empty v-else description="所选范围内暂无已录入成绩" :image-size="70" />
      </div>
      <div class="card">
        <div class="card-title">
          <span class="t">成绩等级分布</span>
        </div>
        <ChartBox v-if="distOption" :option="distOption" height="290px" />
        <el-empty v-else description="暂无成绩分布数据" :image-size="70" />
      </div>
    </div>

    <!-- 教学班与公告 -->
    <div class="grid-2-1">
      <div class="card">
        <div class="card-title">
          <span class="t">教学班成绩进度</span>
          <el-button link type="primary" @click="router.push('/teacher/offerings')">全部教学班</el-button>
        </div>
        <div v-if="data?.offerings?.length" class="off-list">
          <div v-for="o in data.offerings" :key="o.id" class="off-item" @click="router.push(`/teacher/grade/${o.id}`)">
            <div class="off-main">
              <div class="off-name">
                {{ o.courseName }}
                <el-tag :type="statusMeta(o.gradeStatus).type" effect="light" size="small" round>{{ statusMeta(o.gradeStatus).label }}</el-tag>
              </div>
              <div class="off-sub">{{ o.semesterName }} · {{ o.schedule || '待定时间' }} · {{ o.location || '待定教室' }} · {{ o.enrolledCount }} 人</div>
            </div>
            <div class="off-prog">
              <div class="off-prog-text"><b>{{ o.gradedCount || 0 }}</b> / {{ o.enrolledCount || 0 }} 已录</div>
              <el-progress :percentage="o.enrolledCount ? Math.round(((o.gradedCount || 0) / o.enrolledCount) * 100) : 0" :stroke-width="6" :show-text="false" :color="statusMeta(o.gradeStatus).color" />
            </div>
            <el-button type="primary" plain size="small" round @click.stop="router.push(`/teacher/grade/${o.id}`)">
              {{ o.gradeStatus === 'DRAFT' || o.gradeStatus === 'REJECTED' ? '录入成绩' : '查看成绩' }}
            </el-button>
          </div>
        </div>
        <el-empty v-else description="所选学期暂无教学班" :image-size="70" />
      </div>

      <div class="card">
        <div class="card-title">
          <span class="t">最新公告</span>
          <el-button link type="primary" @click="router.push('/teacher/notices')">更多</el-button>
        </div>
        <div v-if="notices.length" class="nt-list">
          <div v-for="n in notices" :key="n.id" class="nt-item" @click="router.push('/teacher/notices')">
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
import { Calendar, Refresh } from '@element-plus/icons-vue'
import StatCard from '../../components/StatCard.vue'
import ChartBox from '../../components/ChartBox.vue'
import { teacherDashboard, listSemesters, pageNotices } from '../../api'
import { GRADE_STATUS, fmtNum, fmtScore, fmtTime, distToArray } from '../../utils/format'

const router = useRouter()
const loading = ref(true)
const data = ref(null)
const semesters = ref([])
const notices = ref([])
const semesterId = ref(0)

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 12) return '上午好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

function formatSemester(name) {
  return name || '全部学期'
}
function statusMeta(status) {
  const map = {
    DRAFT: { type: 'info', color: '#9aa6bc' },
    SUBMITTED: { type: 'warning', color: '#f59e0b' },
    PUBLISHED: { type: 'success', color: '#22b573' },
    REJECTED: { type: 'danger', color: '#ef4444' }
  }
  return { ...(GRADE_STATUS[status] || { label: '未知', type: 'info' }), color: (map[status] || {}).color || '#9aa6bc' }
}

const avgOption = computed(() => {
  const list = (data.value?.offeringStats || []).filter((s) => s.avgScore != null)
  if (!list.length) return null
  const sorted = [...list].sort((a, b) => Number(b.avgScore) - Number(a.avgScore))
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(20,32,60,.92)',
      borderWidth: 0,
      textStyle: { color: '#fff', fontSize: 12 },
      formatter: (params) => {
        const item = sorted[params[0].dataIndex]
        return `<b>${item.courseName}</b>（${item.semesterName}）<br/>平均分：<b>${fmtScore(item.avgScore)}</b> 分　及格率：${fmtNum(item.passRate, 1)}%<br/>最高分：${fmtScore(item.maxScore)}　最低分：${fmtScore(item.minScore)}<br/>已录人数：${item.gradedCount} 人`
      }
    },
    grid: { left: 8, right: 20, top: 26, bottom: 6, containLabel: true },
    xAxis: {
      type: 'category',
      data: sorted.map((s) => s.courseName),
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#dfe5f0' } },
      axisLabel: { color: '#5b667c', fontSize: 11.5, interval: 0, width: 84, overflow: 'break' }
    },
    yAxis: {
      type: 'value',
      max: 100,
      splitLine: { lineStyle: { color: '#eef1f7', type: 'dashed' } },
      axisLabel: { color: '#9aa4b8', fontSize: 11 }
    },
    series: [
      {
        type: 'bar',
        barMaxWidth: 34,
        data: sorted.map((s) => Number(s.avgScore)),
        itemStyle: {
          borderRadius: [7, 7, 0, 0],
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: '#5b86ff' },
              { offset: 1, color: '#3d6df2' }
            ]
          }
        },
        label: { show: true, position: 'top', color: '#2b3a55', fontWeight: 600, fontSize: 12, formatter: (p) => fmtScore(p.value) }
      }
    ]
  }
})

const distOption = computed(() => {
  const d = data.value?.distribution
  if (!d || !Object.values(d).some((v) => v > 0)) return null
  return {
    tooltip: { trigger: 'item', backgroundColor: 'rgba(20,32,60,.92)', borderWidth: 0, textStyle: { color: '#fff', fontSize: 12 }, formatter: '{b}：{c} 人（{d}%）' },
    legend: { bottom: 0, icon: 'circle', itemWidth: 8, itemHeight: 8, itemGap: 12, textStyle: { color: '#5b667c', fontSize: 12 } },
    series: [
      {
        type: 'pie',
        radius: ['50%', '72%'],
        center: ['50%', '44%'],
        itemStyle: { borderColor: '#fff', borderWidth: 3, borderRadius: 6 },
        label: { show: false },
        emphasis: { scale: true, scaleSize: 5, label: { show: true, formatter: '{b}\n{c} 人', fontSize: 13, fontWeight: 600, color: '#1b2436' } },
        data: distToArray(d)
      }
    ]
  }
})

async function load() {
  loading.value = true
  try {
    const res = await teacherDashboard({ semesterId: semesterId.value })
    data.value = res.data
  } catch (e) {
    // 忽略
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  try {
    const [s, n] = await Promise.all([listSemesters(), pageNotices({ page: 1, size: 3 })])
    semesters.value = s.data || []
    notices.value = n.data.records || []
    const cur = semesters.value.find((x) => x.isCurrent === 1) || semesters.value[0]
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
  background: linear-gradient(118deg, #14265a 0%, #1f469f 55%, #2f7bd8 100%);
  box-shadow: 0 14px 30px rgba(23, 62, 150, 0.25);
}
.hero-globe {
  position: absolute;
  right: 210px;
  top: -100px;
  width: 270px;
  height: 270px;
  border-radius: 50%;
  background: radial-gradient(circle at 35% 35%, rgba(255, 255, 255, 0.15), rgba(255, 255, 255, 0) 68%);
  pointer-events: none;
}
.hero-eyebrow {
  font-size: 12px;
  letter-spacing: 1.6px;
  color: #a9c9ff;
  margin-bottom: 6px;
}
.hero-left h2 {
  margin: 0 0 8px;
  font-size: 23px;
  font-weight: 800;
  letter-spacing: 0.6px;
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
  gap: 10px;
}
.hero-chip {
  min-width: 78px;
  padding: 8px 14px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.18);
  text-align: center;
}
.hero-chip.alert {
  background: rgba(239, 68, 68, 0.28);
  border-color: rgba(255, 160, 160, 0.5);
}
.hc-label {
  font-size: 12px;
  color: rgba(226, 234, 255, 0.82);
  margin-bottom: 2px;
}
.hc-num {
  font-size: 24px;
  font-weight: 800;
  line-height: 1.1;
  font-variant-numeric: tabular-nums;
}
.hc-num.warn {
  color: #ffd166;
}
.hero-chip.alert .hc-num {
  color: #ffb3b3;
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
.reject-alert {
  border-radius: 12px;
}

.off-list {
  display: flex;
  flex-direction: column;
}
.off-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 8px;
  border-bottom: 1px solid #f0f3f9;
  cursor: pointer;
  border-radius: 8px;
  transition: background 0.15s ease;
}
.off-item:last-child {
  border-bottom: none;
}
.off-item:hover {
  background: #f5f8ff;
}
.off-main {
  flex: 1;
  min-width: 0;
}
.off-name {
  display: flex;
  align-items: center;
  gap: 7px;
  font-weight: 600;
  color: var(--c-ink);
  font-size: 14.5px;
  margin-bottom: 4px;
  flex-wrap: wrap;
}
.off-sub {
  font-size: 12.5px;
  color: var(--c-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.off-prog {
  width: 150px;
  flex-shrink: 0;
}
.off-prog-text {
  font-size: 12.5px;
  color: var(--c-muted);
  margin-bottom: 5px;
  text-align: right;
}
.off-prog-text b {
  color: var(--c-ink);
  font-weight: 700;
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
  }
  .hero-chip {
    flex: 1;
  }
  .off-item {
    flex-wrap: wrap;
  }
  .off-prog {
    width: 100%;
    order: 3;
  }
  .off-prog-text {
    text-align: left;
  }
}
</style>