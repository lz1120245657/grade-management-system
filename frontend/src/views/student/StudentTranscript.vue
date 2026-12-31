<template>
  <div class="page" v-loading="loading">
    <div class="page-head no-print">
      <div>
        <h2>电子成绩单</h2>
        <p class="sub">汇总各学期已发布的课程成绩与累计绩点、排名信息，可直接打印或另存为 PDF 作为成绩证明参考</p>
      </div>
      <div class="page-head-actions">
        <el-button type="primary" :icon="Printer" @click="print">打印成绩单</el-button>
      </div>
    </div>

    <div class="card transcript print-area" v-if="transcript">
      <!-- 成绩单抬头 -->
      <div class="tr-header">
        <div class="tr-school">江西理工大学</div>
        <h1 class="tr-title">学生成绩单</h1>
        <div class="tr-sub">ACADEMIC TRANSCRIPT · 全日制本科生</div>
      </div>

      <div class="tr-info">
        <div><span>姓名</span><b>{{ overview?.name || '—' }}</b></div>
        <div><span>学号</span><b>{{ overview?.studentNo || '—' }}</b></div>
        <div><span>班级</span><b>{{ overview?.className || '—' }}</b></div>
        <div><span>专业</span><b>{{ overview?.majorName || '—' }}</b></div>
        <div><span>学院</span><b>{{ overview?.deptName || '—' }}</b></div>
        <div><span>打印日期</span><b>{{ today }}</b></div>
      </div>

      <!-- 各学期明细 -->
      <template v-if="transcript.semesters?.length">
        <section v-for="sem in transcript.semesters" :key="sem.semesterId" class="tr-semester">
          <div class="tr-sem-head">
            <div class="tr-sem-name">{{ sem.semesterName }}</div>
            <div class="tr-sem-sum">
              修读 {{ sem.courseCount }} 门 · 获得 {{ fmtScore(sem.earnedCredits) }} / {{ fmtScore(sem.totalCredits) }} 学分 · 加权平均 {{ fmtNum(sem.weightedAvg, 2) }} · GPA {{ fmtNum(sem.gpa, 2) }}
              <span v-if="sem.failCount > 0" class="tr-fail">（不及格 {{ sem.failCount }} 门）</span>
            </div>
          </div>
          <table class="tr-table">
            <thead>
              <tr>
                <th style="width: 92px">课程编码</th>
                <th>课程名称</th>
                <th style="width: 64px">性质</th>
                <th style="width: 58px">学分</th>
                <th style="width: 64px">平时</th>
                <th style="width: 64px">期末</th>
                <th style="width: 64px">总评</th>
                <th style="width: 68px">等级</th>
                <th style="width: 58px">绩点</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="c in sem.courses" :key="c.gradeId">
                <td class="mono">{{ c.courseCode }}</td>
                <td class="cname">{{ c.courseName }}<span class="tname">{{ c.teacherName }}</span></td>
                <td>{{ c.courseType }}</td>
                <td class="mono">{{ c.credit }}</td>
                <td class="mono">{{ fmtScore(c.usualScore) }}</td>
                <td class="mono">{{ fmtScore(c.examScore) }}</td>
                <td class="mono strong" :class="{ 'tr-fail-text': c.totalScore < 60 }">{{ fmtScore(c.totalScore) }}</td>
                <td :class="{ 'tr-fail-text': c.totalScore < 60 }">{{ c.gradeLevel }}</td>
                <td class="mono">{{ fmtNum(c.gradePoint, 1) }}</td>
              </tr>
            </tbody>
          </table>
        </section>
      </template>
      <el-empty v-else class="no-print" description="暂无已发布成绩，暂无法生成成绩单" :image-size="80" />

      <!-- 累计汇总 -->
      <section class="tr-overall" v-if="transcript.overall">
        <div class="tr-overall-title">累计学业情况（全部已发布成绩）</div>
        <div class="tr-overall-grid">
          <div class="tr-ov"><span>修读课程</span><b>{{ transcript.overall.courseCount }} 门</b></div>
          <div class="tr-ov"><span>获得学分</span><b>{{ fmtScore(transcript.overall.earnedCredits) }} / {{ fmtScore(transcript.overall.totalCredits) }}</b></div>
          <div class="tr-ov"><span>加权平均分</span><b>{{ fmtNum(transcript.overall.weightedAvg, 2) }}</b></div>
          <div class="tr-ov"><span>平均学分绩点</span><b class="accent">{{ fmtNum(transcript.overall.gpa, 2) }}</b></div>
          <div class="tr-ov"><span>不及格课程</span><b :class="{ 'tr-fail-text': transcript.overall.failCount > 0 }">{{ transcript.overall.failCount }} 门</b></div>
        </div>
        <div class="tr-overall-sub" v-if="overview">
          班级排名 {{ overview.classRank }} / {{ overview.classTotal }} · 专业排名 {{ overview.majorRank }} / {{ overview.majorTotal }} · GPA 为学分加权平均绩点（满绩 4.0）
        </div>
      </section>

      <div class="tr-note">
        <div><b>成绩与绩点说明：</b>总评成绩按各门课程设置的平时成绩与期末成绩比例加权计算（默认平时 30%、期末 70%），保留 1 位小数；等级划分：优秀（90–100）、良好（80–89）、中等（70–79）、及格（60–69）、不及格（&lt;60）；绩点换算：90 分及以上 4.0，85–89 为 3.7，82–84 为 3.3，78–81 为 3.0，75–77 为 2.7，72–74 为 2.3，68–71 为 2.0，64–67 为 1.5，60–63 为 1.0，60 分以下为 0。</div>
        <div class="tr-note-foot">本成绩单由大学成绩管理系统根据教务审核发布的成绩自动生成，仅供参考，正式成绩证明以教务处盖章文件为准。</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Printer } from '@element-plus/icons-vue'
import { getTranscript, studentOverview } from '../../api'
import { fmtNum, fmtScore } from '../../utils/format'

const loading = ref(true)
const transcript = ref(null)
const overview = ref(null)

const today = computed(() => {
  const d = new Date()
  return `${d.getFullYear()}年${String(d.getMonth() + 1).padStart(2, '0')}月${String(d.getDate()).padStart(2, '0')}日`
})

function print() {
  window.print()
}

onMounted(async () => {
  loading.value = true
  try {
    const [t, o] = await Promise.all([getTranscript({}), studentOverview()])
    transcript.value = t.data
    overview.value = o.data
  } catch (e) {
    // 忽略
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.transcript {
  padding: 34px 42px 30px;
  max-width: 980px;
  margin: 0 auto;
  width: 100%;
}
.tr-header {
  text-align: center;
  padding-bottom: 18px;
  border-bottom: 2px solid #1b2436;
}
.tr-school {
  font-size: 15px;
  letter-spacing: 6px;
  color: #5b667c;
  font-weight: 600;
  margin-bottom: 6px;
}
.tr-title {
  margin: 0;
  font-size: 30px;
  font-weight: 800;
  letter-spacing: 10px;
  color: #121a2c;
}
.tr-sub {
  margin-top: 6px;
  font-size: 11.5px;
  letter-spacing: 3px;
  color: #8b96ab;
}

.tr-info {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px 20px;
  padding: 16px 4px;
  border-bottom: 1px solid #dfe5f0;
}
.tr-info > div {
  display: flex;
  gap: 8px;
  font-size: 14px;
  align-items: baseline;
}
.tr-info span {
  color: #8b96ab;
  font-size: 13px;
  flex-shrink: 0;
}
.tr-info b {
  color: #1b2436;
  font-weight: 600;
}

.tr-semester {
  margin-top: 22px;
  page-break-inside: avoid;
}
.tr-sem-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 8px;
}
.tr-sem-name {
  font-size: 16px;
  font-weight: 700;
  color: #1b2436;
  padding-left: 10px;
  border-left: 4px solid #3d6df2;
}
.tr-sem-sum {
  font-size: 12.5px;
  color: #5b667c;
}
.tr-fail {
  color: #d64545;
}
.tr-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13.5px;
}
.tr-table th {
  background: #f3f6fc;
  color: #465269;
  font-weight: 600;
  padding: 8px 8px;
  border: 1px solid #dfe5f0;
  text-align: center;
  white-space: nowrap;
}
.tr-table td {
  padding: 8px 8px;
  border: 1px solid #e5eaf3;
  text-align: center;
  color: #2b3548;
}
.tr-table td.cname {
  text-align: left;
  font-weight: 600;
}
.tr-table .tname {
  font-weight: 400;
  color: #8b96ab;
  font-size: 12px;
  margin-left: 6px;
}
.tr-table .mono {
  font-variant-numeric: tabular-nums;
}
.tr-table .strong {
  font-weight: 700;
}
.tr-fail-text {
  color: #d64545 !important;
}

.tr-overall {
  margin-top: 24px;
  border: 1px solid #dbe4f5;
  background: #f7faff;
  border-radius: 12px;
  padding: 16px 18px 14px;
  page-break-inside: avoid;
}
.tr-overall-title {
  font-size: 14.5px;
  font-weight: 700;
  color: #1b2436;
  margin-bottom: 12px;
}
.tr-overall-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 8px;
}
.tr-ov {
  background: #fff;
  border: 1px solid #e3eaf7;
  border-radius: 9px;
  padding: 9px 6px;
  text-align: center;
}
.tr-ov span {
  display: block;
  font-size: 12px;
  color: #8b96ab;
  margin-bottom: 3px;
  white-space: nowrap;
}
.tr-ov b {
  font-size: 16px;
  color: #1b2436;
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}
.tr-ov b.accent {
  color: #3d6df2;
}
.tr-overall-sub {
  margin-top: 10px;
  font-size: 12.5px;
  color: #5b667c;
  text-align: center;
}

.tr-note {
  margin-top: 22px;
  padding-top: 12px;
  border-top: 1px dashed #dfe5f0;
  font-size: 12px;
  line-height: 1.8;
  color: #7a869c;
}
.tr-note b {
  color: #5b667c;
}
.tr-note-foot {
  margin-top: 6px;
  color: #9aa4b8;
}

@media (max-width: 760px) {
  .transcript {
    padding: 20px 14px;
  }
  .tr-title {
    font-size: 22px;
    letter-spacing: 4px;
  }
  .tr-info {
    grid-template-columns: 1fr 1fr;
  }
  .tr-table {
    font-size: 12px;
  }
  .tr-table th,
  .tr-table td {
    padding: 6px 4px;
  }
  .tr-overall-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .transcript {
    overflow-x: auto;
  }
}

@media print {
  .transcript {
    max-width: none;
    padding: 0;
    border: none;
    box-shadow: none;
  }
  .tr-semester {
    page-break-inside: avoid;
  }
}
</style>