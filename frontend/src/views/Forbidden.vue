<template>
  <div class="panel forbidden">
    <h1>403</h1>
    <p>当前账号没有访问该模块的权限。</p>
    <el-button type="primary" @click="$router.push('/dashboard')">返回控制面板</el-button>
  </div>
</template>

<style scoped>
.forbidden {
  text-align: center;
  padding: 70px 20px;
}

.forbidden h1 {
  margin: 0;
  font-size: 64px;
  color: #1d4ed8;
}

.forbidden p {
  color: #667085;
  margin: 12px 0 24px;
}
</style>
