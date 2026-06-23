<template>
  <main class="login-page">
    <section class="login-panel">
      <div class="intro">
        <h1>学生信息管理系统</h1>
        <p>统一管理学生、班级、课程、成绩和操作日志。</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" class="login-form" @keyup.enter="submit">
        <h2>用户登录</h2>
        <el-form-item prop="username">
          <el-input v-model="form.username" size="large" placeholder="用户名" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" size="large" type="password" show-password placeholder="密码" />
        </el-form-item>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="submit">登录</el-button>
        <div class="demo">
          <span>演示账号：</span>
          <code>admin / Admin@123456</code>
        </div>
      </el-form>
    </section>
  </main>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: 'admin', password: 'Admin@123456' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await auth.login(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch {
    // The request interceptor already shows the backend message.
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  background: linear-gradient(135deg, #eef5ff 0%, #f8fafc 50%, #f5fbf8 100%);
}

.login-panel {
  width: min(920px, 100%);
  min-height: 480px;
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  background: #fff;
  border: 1px solid #e5eaf3;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 24px 80px rgba(24, 32, 47, 0.12);
}

.intro {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 52px;
  color: #fff;
  background: #1d4ed8;
}

.intro h1 {
  margin: 0 0 18px;
  font-size: 40px;
}

.intro p {
  margin: 0;
  font-size: 18px;
  line-height: 1.7;
}

.login-form {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 44px;
}

.login-form h2 {
  margin: 0 0 24px;
  font-size: 24px;
}

.submit {
  width: 100%;
}

.demo {
  margin-top: 18px;
  color: #667085;
  font-size: 13px;
}

code {
  color: #1d4ed8;
}

@media (max-width: 760px) {
  .login-panel {
    grid-template-columns: 1fr;
  }

  .intro {
    padding: 34px;
  }

  .intro h1 {
    font-size: 30px;
  }
}
</style>
