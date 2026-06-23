<template>
  <section>
    <div class="page-header">
      <h1 class="page-title">{{ pageTitle }}</h1>
      <div>
        <el-button v-if="auth.role === 'ADMIN'" :loading="exporting" @click="download">导出</el-button>
        <el-button v-if="canWrite" type="primary" @click="openCreate()">新增成绩</el-button>
      </div>
    </div>

    <div class="panel">
      <div v-if="auth.role !== 'STUDENT'" class="toolbar">
        <el-input
          v-model="keyword"
          clearable
          placeholder="输入学生姓名或学号查询"
          style="width: 260px"
          @keyup.enter="loadStudents"
        />
        <el-button @click="loadStudents">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>

      <el-table
        :data="students"
        border
        stripe
        row-key="id"
        v-loading="loading"
        :expand-row-keys="expandedRowKeys"
        @expand-change="handleExpand"
      >
        <el-table-column type="expand">
          <template #default="{ row }">
            <div class="score-detail">
              <div class="detail-header">
                <strong>{{ scoreDetailTitle(row) }}</strong>
                <el-button v-if="canWrite" size="small" type="primary" @click="openCreate(row)">录入该生成绩</el-button>
              </div>
              <el-table :data="scoreMap[row.id] || []" border size="small" v-loading="scoreLoading[row.id]" empty-text="暂无成绩记录">
                <el-table-column prop="courseNo" label="课程编号" width="120" />
                <el-table-column prop="courseName" label="课程名称" />
                <el-table-column prop="score" label="成绩" width="100" />
                <el-table-column prop="semester" label="学期" width="140" />
                <el-table-column prop="teacherName" label="录入教师" width="120" />
                <el-table-column v-if="canWrite || auth.role === 'ADMIN'" label="操作" width="150">
                  <template #default="{ row: score }">
                    <el-button v-if="canWrite" link type="primary" @click="openEdit(score)">编辑</el-button>
                    <el-button v-if="auth.role === 'ADMIN'" link type="danger" @click="remove(score)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="studentNo" label="学号" width="140" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="className" label="班级" />
        <el-table-column v-if="auth.role !== 'STUDENT'" prop="enrollmentYear" label="入学年份" width="110" />
        <el-table-column label="课程数" width="100">
          <template #default="{ row }">{{ stats(row.id).count }}</template>
        </el-table-column>
        <el-table-column label="平均分" width="100">
          <template #default="{ row }">{{ stats(row.id).average }}</template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑成绩' : '新增成绩'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <el-form-item label="学生" prop="studentId">
          <el-select v-model="form.studentId" filterable placeholder="选择学生">
            <el-option v-for="item in studentOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="form.courseId" filterable placeholder="选择课程">
            <el-option v-for="item in courseOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="成绩" prop="score">
          <el-input-number v-model="form.score" :min="0" :max="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="学期" prop="semester">
          <el-input v-model="form.semester" placeholder="例如：2025-2026-1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { courseApi, exportApi, scoreApi, studentApi } from '../../api/modules'
import { useAuthStore } from '../../stores/auth'

const auth = useAuthStore()
const canWrite = computed(() => auth.role === 'ADMIN' || auth.role === 'TEACHER')
const pageTitle = computed(() => {
  if (auth.role === 'STUDENT') return '我的成绩'
  if (auth.role === 'TEACHER') return '成绩录入'
  return '成绩管理'
})

const keyword = ref('')
const loading = ref(false)
const saving = ref(false)
const exporting = ref(false)
const students = ref([])
const courses = ref([])
const expandedRowKeys = ref([])
const scoreMap = reactive({})
const scoreLoading = reactive({})
const dialogVisible = ref(false)
const editing = ref(null)
const formRef = ref()
const form = reactive({
  studentId: null,
  courseId: null,
  score: 60,
  semester: '2025-2026-1',
})

const rules = {
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  score: [{ required: true, message: '请输入成绩', trigger: 'blur' }],
  semester: [{ required: true, message: '请输入学期', trigger: 'blur' }],
}

const studentOptions = computed(() => students.value.map((item) => ({
  label: `${item.studentNo} ${item.name}`,
  value: item.id,
})))

const courseOptions = computed(() => courses.value.map((item) => ({
  label: `${item.courseNo} ${item.name}`,
  value: item.id,
})))

async function loadStudents() {
  loading.value = true
  try {
    const result = await studentApi.list({ keyword: keyword.value || undefined })
    students.value = result.data
    for (const student of students.value.slice(0, 10)) {
      if (!scoreMap[student.id]) {
        loadScores(student.id)
      }
    }
    expandedRowKeys.value = auth.role === 'STUDENT' ? students.value.map((student) => student.id) : []
  } finally {
    loading.value = false
  }
}

async function loadCourses() {
  const result = await courseApi.list()
  courses.value = result.data
}

async function loadScores(studentId) {
  scoreLoading[studentId] = true
  try {
    const result = await scoreApi.list({ studentId })
    scoreMap[studentId] = result.data
  } finally {
    scoreLoading[studentId] = false
  }
}

function handleExpand(row, expandedRows) {
  if (expandedRows.includes(row) && !scoreMap[row.id]) {
    loadScores(row.id)
  }
}

function stats(studentId) {
  const scores = scoreMap[studentId] || []
  if (!scores.length) {
    return { count: 0, average: '-' }
  }
  const total = scores.reduce((sum, item) => sum + Number(item.score || 0), 0)
  return { count: scores.length, average: (total / scores.length).toFixed(2) }
}

function scoreDetailTitle(row) {
  return auth.role === 'STUDENT' ? '课程成绩明细' : `${row.name} 的课程成绩`
}

function reset() {
  keyword.value = ''
  loadStudents()
}

function resetForm(student) {
  editing.value = null
  form.studentId = student?.id || null
  form.courseId = null
  form.score = 60
  form.semester = '2025-2026-1'
}

function openCreate(student) {
  resetForm(student)
  dialogVisible.value = true
}

function openEdit(score) {
  editing.value = score
  form.studentId = score.studentId
  form.courseId = score.courseId
  form.score = Number(score.score)
  form.semester = score.semester
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (editing.value) {
      await scoreApi.update(editing.value.id, form)
    } else {
      await scoreApi.create(form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    await loadScores(form.studentId)
  } finally {
    saving.value = false
  }
}

async function remove(score) {
  await ElMessageBox.confirm('确认删除该成绩？', '提示', { type: 'warning' })
  await scoreApi.remove(score.id)
  ElMessage.success('删除成功')
  await loadScores(score.studentId)
}

async function download() {
  exporting.value = true
  try {
    const response = await exportApi.download('/export/scores')
    const blob = new Blob([response.data], { type: response.headers?.['content-type'] || 'text/csv;charset=utf-8' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = 'scores.csv'
    document.body.appendChild(link)
    link.click()
    URL.revokeObjectURL(link.href)
    document.body.removeChild(link)
    ElMessage.success('导出成功')
  } finally {
    exporting.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadStudents(), loadCourses()])
})
</script>

<style scoped>
.score-detail {
  padding: 12px 18px 18px 54px;
  background: #f8fafc;
}

.detail-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}
</style>
