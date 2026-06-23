<template>
  <CrudPage
    :title="pageTitle"
    :searchable="auth.role !== 'STUDENT'"
    :class-filter="auth.role !== 'STUDENT'"
    :columns="columns"
    :fields="fields"
    :api="studentApi"
    :export-url="auth.role === 'ADMIN' ? '/export/students' : ''"
    :permissions="{ create: auth.role === 'ADMIN', edit: auth.role === 'ADMIN', delete: auth.role === 'ADMIN' }"
  />
</template>

<script setup>
import CrudPage from '../../components/CrudPage.vue'
import { studentApi } from '../../api/modules'
import { useAuthStore } from '../../stores/auth'
import { computed } from 'vue'

const auth = useAuthStore()
const pageTitle = computed(() => (auth.role === 'STUDENT' ? '个人信息' : auth.role === 'TEACHER' ? '学生查询' : '学生管理'))
const columns = [
  { prop: 'studentNo', label: '学号' },
  { prop: 'name', label: '姓名' },
  { prop: 'gender', label: '性别', formatter: (row) => (row.gender === 'MALE' ? '男' : '女') },
  { prop: 'className', label: '班级' },
  { prop: 'phone', label: '手机号' },
  { prop: 'email', label: '邮箱', width: 180 },
  { prop: 'enrollmentYear', label: '入学年份' },
]
const fields = [
  { prop: 'studentNo', label: '学号', required: true },
  { prop: 'name', label: '姓名', required: true },
  { prop: 'gender', label: '性别', type: 'select', required: true, options: [{ label: '男', value: 'MALE' }, { label: '女', value: 'FEMALE' }] },
  { prop: 'birthday', label: '生日', type: 'date' },
  { prop: 'phone', label: '手机号' },
  { prop: 'email', label: '邮箱' },
  { prop: 'enrollmentYear', label: '入学年份' },
  { prop: 'classId', label: '班级', type: 'select', source: 'classes', options: [] },
]
</script>
