<template>
  <CrudPage title="用户管理" :columns="columns" :fields="fields" :api="userApi" export-url="/export/users" />
</template>

<script setup>
import CrudPage from '../../components/CrudPage.vue'
import { userApi } from '../../api/modules'

const columns = [
  { prop: 'username', label: '用户名' },
  { prop: 'realName', label: '姓名' },
  { prop: 'role', label: '角色' },
  { prop: 'status', label: '状态' },
  { prop: 'lastLoginAt', label: '最后登录', width: 180 },
]
const fields = [
  { prop: 'username', label: '用户名', required: true },
  { prop: 'password', label: '密码', type: 'password' },
  { prop: 'realName', label: '姓名', required: true },
  { prop: 'role', label: '角色', type: 'select', required: true, options: [{ label: '管理员', value: 'ADMIN' }, { label: '教师', value: 'TEACHER' }, { label: '学生', value: 'STUDENT' }] },
  { prop: 'status', label: '状态', type: 'select', required: true, default: 'ENABLED', options: [{ label: '启用', value: 'ENABLED' }, { label: '禁用', value: 'DISABLED' }] },
]
</script>
