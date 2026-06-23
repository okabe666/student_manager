<template>
  <CrudPage
    :title="pageTitle"
    searchable
    :columns="columns"
    :fields="fields"
    :api="courseApi"
    :export-url="auth.role === 'ADMIN' ? '/export/courses' : ''"
    :permissions="{ create: auth.role === 'ADMIN', edit: auth.role === 'ADMIN', delete: auth.role === 'ADMIN' }"
  />
</template>

<script setup>
import CrudPage from '../../components/CrudPage.vue'
import { courseApi } from '../../api/modules'
import { useAuthStore } from '../../stores/auth'
import { computed } from 'vue'

const auth = useAuthStore()
const pageTitle = computed(() => {
  if (auth.role === 'STUDENT') return '我的课程'
  if (auth.role === 'TEACHER') return '授课课程'
  return '课程管理'
})
const columns = [
  { prop: 'courseNo', label: '课程编号' },
  { prop: 'name', label: '课程名称' },
  { prop: 'credit', label: '学分' },
  { prop: 'teacherName', label: '任课教师' },
]
const fields = [
  { prop: 'courseNo', label: '课程编号', required: true },
  { prop: 'name', label: '课程名称', required: true },
  { prop: 'credit', label: '学分', type: 'number', min: 0.5, required: true, default: 3 },
]
</script>
