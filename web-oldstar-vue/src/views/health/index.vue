<template>
  <div class="app-container">
    <el-card class="health-card">
      <div slot="header">
        <span>系统健康检查</span>
      </div>
      <div v-loading="loading">
        <template v-if="healthData">
          <el-alert
            title="服务正常：后端服务运行中（端口 8099）"
            type="success"
            show-icon
            :closable="false"
            style="margin-bottom: 20px;"
          />
          <el-form label-width="100px">
            <el-form-item label="服务状态">
              <el-tag type="success">{{ healthData.status }}</el-tag>
            </el-form-item>
            <el-form-item label="服务名称">
              <span>{{ healthData.service }}</span>
            </el-form-item>
            <el-form-item label="检查时间">
              <span>{{ checkTime }}</span>
            </el-form-item>
          </el-form>
        </template>
        <el-button type="primary" @click="fetchHealth">重新检查</el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
import { getHealth } from '@/api/health'

export default {
  name: 'Health',
  data() {
    return {
      loading: false,
      healthData: null,
      checkTime: ''
    }
  },
  mounted() {
    this.fetchHealth()
  },
  methods: {
    fetchHealth() {
      this.loading = true
      getHealth()
        .then(res => {
          this.healthData = res.data
          this.checkTime = new Date().toLocaleString()
        })
        .catch(() => {
          this.healthData = null
        })
        .finally(() => {
          this.loading = false
        })
    }
  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}
.health-card {
  max-width: 600px;
  margin: 40px auto;
}
</style>
