<template>
  <section>
    <div class="page-header">
      <h1 class="page-title">{{ pageTitle }}</h1>
      <span class="muted">当前登录：{{ auth.user?.realName }}</span>
    </div>

    <div class="stats">
      <div v-for="item in cards" :key="item.label" class="stat-card">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
      </div>
    </div>

    <div class="overview">
      <div class="panel notice">
        <h2>{{ overviewTitle }}</h2>
        <p>{{ overviewText }}</p>
      </div>
      <div class="panel notice">
        <h2>{{ taskTitle }}</h2>
        <ul>
          <li v-for="item in tasks" :key="item">{{ item }}</li>
        </ul>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { dashboardApi } from '../api/modules'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const stats = ref({
  users: 0,
  students: 0,
  classes: 0,
  courses: 0,
  scores: 0,
  majors: 0,
  averageClassSize: 0,
  averageScoresPerStudent: 0,
  studentNo: '',
  className: '',
  personalCourses: 0,
  personalAverage: 0,
  teacherCourses: 0,
  teacherScoreRecords: 0,
})

const pageTitle = computed(() => ({
  ADMIN: '系统概览',
  TEACHER: '教学概览',
  STUDENT: '学习概览',
}[auth.role] || '控制面板'))

const cards = computed(() => {
  if (auth.role === 'STUDENT') {
    return [
      { label: '学号', value: stats.value.studentNo || '-' },
      { label: '所在班级', value: stats.value.className || '-' },
      { label: '已修课程', value: stats.value.personalCourses },
      { label: '平均成绩', value: stats.value.personalAverage || '-' },
    ]
  }
  if (auth.role === 'TEACHER') {
    return [
      { label: '授课课程', value: stats.value.teacherCourses },
      { label: '成绩记录', value: stats.value.teacherScoreRecords },
      { label: '学生规模', value: stats.value.students },
      { label: '教学班级', value: stats.value.classes },
    ]
  }
  return [
    { label: '用户数', value: stats.value.users },
    { label: '学生数', value: stats.value.students },
    { label: '班级数', value: stats.value.classes },
    { label: '课程数', value: stats.value.courses },
    { label: '成绩记录', value: stats.value.scores },
  ]
})

const overviewTitle = computed(() => ({
  ADMIN: '系统情况概览',
  TEACHER: '教学情况概览',
  STUDENT: '个人学习情况',
}[auth.role] || '概览'))

const overviewText = computed(() => {
  if (auth.role === 'STUDENT') {
    return `你当前归属 ${stats.value.className || '未分配班级'}，系统已记录 ${stats.value.personalCourses} 门课程成绩，平均成绩为 ${stats.value.personalAverage || '-'}。`
  }
  if (auth.role === 'TEACHER') {
    return `当前教学范围覆盖 ${stats.value.classes} 个教学班、${stats.value.students} 名学生，已形成 ${stats.value.teacherScoreRecords} 条成绩记录，可按学生展开查看各科成绩。`
  }
  return `当前共覆盖 ${stats.value.majors} 个专业方向、${stats.value.classes} 个教学班，平均每班约 ${stats.value.averageClassSize} 名学生，系统已汇总 ${stats.value.scores} 条课程成绩记录。`
})

const taskTitle = computed(() => ({
  ADMIN: '近期工作',
  TEACHER: '教学提醒',
  STUDENT: '学习提醒',
}[auth.role] || '提示'))

const tasks = computed(() => {
  if (auth.role === 'STUDENT') {
    return ['查看个人基础信息是否准确。', '定期查看各课程成绩，关注薄弱课程。', '如成绩或信息有误，及时联系任课教师或管理员。']
  }
  if (auth.role === 'TEACHER') {
    return ['按学生姓名或学号快速定位学生。', '展开学生成绩明细，完成课程成绩录入与修正。', '关注班级整体成绩记录是否完整。']
  }
  return ['维护用户、班级、学生、课程等基础数据。', '定期导出学生与成绩数据，用于归档和检查。', '查看操作日志，跟踪关键数据变更。']
})

onMounted(async () => {
  const result = await dashboardApi.stats()
  stats.value = result.data
})
</script>

<style scoped>
.stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 14px;
  margin-bottom: 18px;
}

.stat-card {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 20px;
  background: #fff;
  border: 1px solid #e5eaf3;
  border-radius: 8px;
}

.stat-card span {
  color: #667085;
}

.stat-card strong {
  font-size: 28px;
  color: #1d4ed8;
  word-break: break-word;
}

.overview {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(280px, 0.8fr);
  gap: 14px;
}

.notice h2 {
  margin-top: 0;
  font-size: 18px;
}

.notice p {
  color: #475467;
  line-height: 1.8;
}

.notice ul {
  margin: 0;
  padding-left: 20px;
  color: #475467;
  line-height: 1.9;
}

@media (max-width: 900px) {
  .overview {
    grid-template-columns: 1fr;
  }
}
</style>
