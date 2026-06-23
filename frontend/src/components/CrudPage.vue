<template>
  <section>
    <div class="page-header">
      <h1 class="page-title">{{ title }}</h1>
      <div>
        <el-button v-if="exportUrl" :loading="exporting" @click="download">导出</el-button>
        <el-button v-if="canCreate" type="primary" @click="openCreate">新增</el-button>
      </div>
    </div>

    <div class="panel">
      <div v-if="searchable" class="toolbar">
        <el-input v-model="keyword" clearable placeholder="输入关键词查询" style="width: 240px" @keyup.enter="load" />
        <el-select v-if="classFilter" v-model="classId" clearable placeholder="选择班级" style="width: 200px">
          <el-option v-for="item in classes" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
        <el-button @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>

      <el-table :data="rows" border stripe v-loading="loading">
        <el-table-column
          v-for="column in columns"
          :key="column.prop"
          :prop="column.prop"
          :label="column.label"
          :formatter="column.formatter"
          :min-width="column.width || 120"
        />
        <el-table-column v-if="canEdit || canDelete" label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button v-if="canEdit" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="canDelete" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑' : '新增'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <el-form-item v-for="field in fields" :key="field.prop" :label="field.label" :prop="field.prop">
          <el-select v-if="field.type === 'select'" v-model="form[field.prop]" clearable :placeholder="field.label">
            <el-option v-for="option in field.options" :key="option.value" :label="option.label" :value="option.value" />
          </el-select>
          <el-date-picker v-else-if="field.type === 'date'" v-model="form[field.prop]" value-format="YYYY-MM-DD" type="date" :placeholder="field.label" />
          <el-input-number v-else-if="field.type === 'number'" v-model="form[field.prop]" :min="field.min ?? 0" :max="field.max" style="width: 100%" />
          <el-input v-else-if="field.type === 'password'" v-model="form[field.prop]" type="password" show-password :placeholder="field.label" />
          <el-input v-else v-model="form[field.prop]" :placeholder="field.label" />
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
import { classApi, exportApi } from '../api/modules'

const props = defineProps({
  title: String,
  columns: Array,
  fields: { type: Array, default: () => [] },
  api: Object,
  searchable: Boolean,
  classFilter: Boolean,
  permissions: Object,
  exportUrl: String,
})

const rows = ref([])
const classes = ref([])
const loading = ref(false)
const saving = ref(false)
const exporting = ref(false)
const keyword = ref('')
const classId = ref()
const dialogVisible = ref(false)
const editing = ref(null)
const formRef = ref()
const form = reactive({})

const canCreate = computed(() => props.permissions?.create !== false && props.fields.length > 0)
const canEdit = computed(() => props.permissions?.edit !== false && props.fields.length > 0)
const canDelete = computed(() => props.permissions?.delete !== false)
const rules = computed(() => Object.fromEntries(props.fields.filter((field) => field.required).map((field) => [field.prop, [{ required: true, message: `请输入${field.label}`, trigger: 'blur' }]])))

function resetForm(row = {}) {
  props.fields.forEach((field) => {
    form[field.prop] = row[field.prop] ?? field.default ?? null
  })
}

async function load() {
  loading.value = true
  try {
    const params = {}
    if (props.searchable && keyword.value) params.keyword = keyword.value
    if (props.classFilter && classId.value) params.classId = classId.value
    const result = await props.api.list(params)
    rows.value = result.data
  } finally {
    loading.value = false
  }
}

function reset() {
  keyword.value = ''
  classId.value = undefined
  load()
}

function openCreate() {
  editing.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  editing.value = row
  resetForm(row)
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (editing.value) {
      await props.api.update(editing.value.id, form)
    } else {
      await props.api.create(form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm('确认删除该记录？', '提示', { type: 'warning' })
  await props.api.remove(row.id)
  ElMessage.success('删除成功')
  await load()
}

async function download() {
  exporting.value = true
  try {
    const response = await exportApi.download(props.exportUrl)
    const disposition = response.headers?.['content-disposition'] || ''
    const matched = disposition.match(/filename\*=UTF-8''([^;]+)|filename="?([^"]+)"?/)
    const filename = decodeURIComponent(matched?.[1] || matched?.[2] || `${props.title}.csv`)
    const blob = new Blob([response.data], { type: response.headers?.['content-type'] || 'text/csv;charset=utf-8' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = filename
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
  if (props.classFilter || props.fields.some((field) => field.source === 'classes')) {
    const result = await classApi.list()
    classes.value = result.data
    props.fields.filter((field) => field.source === 'classes').forEach((field) => {
      field.options = classes.value.map((item) => ({ label: item.name, value: item.id }))
    })
  }
  await load()
})
</script>
