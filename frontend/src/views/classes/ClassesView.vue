<template>
  <CrudPage
    :title="auth.role === 'TEACHER' ? '班级信息' : '班级管理'"
    :columns="columns"
    :fields="fields"
    :api="classApi"
    :export-url="auth.role === 'ADMIN' ? '/export/classes' : ''"
    :permissions="{ create: auth.role === 'ADMIN', edit: auth.role === 'ADMIN', delete: auth.role === 'ADMIN' }"
  />
</template>

<script setup>
import CrudPage from '../../components/CrudPage.vue'
import { classApi } from '../../api/modules'
import { useAuthStore } from '../../stores/auth'

const auth = useAuthStore()
const columns = [
  { prop: 'name', label: '班级名称' },
  { prop: 'major', label: '专业' },
  { prop: 'grade', label: '年级' },
  { prop: 'headTeacher', label: '班主任' },
]
const fields = [
  { prop: 'name', label: '班级名称', required: true },
  { prop: 'major', label: '专业', required: true },
  { prop: 'grade', label: '年级', required: true },
  { prop: 'headTeacher', label: '班主任' },
]
</script>
