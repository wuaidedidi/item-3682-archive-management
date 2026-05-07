<template>
  <div class="dashboard">
    <div class="page-header">
      <h2>工作台</h2>
      <p>欢迎回来，{{ userStore.nickname }}</p>
    </div>

    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="6" v-for="item in statCards" :key="item.key">
        <div class="stat-card" :style="{ borderTop: `3px solid ${item.color}` }">
          <div class="stat-info">
            <p class="stat-label">{{ item.label }}</p>
            <h3 class="stat-value">{{ stats[item.key] || 0 }}</h3>
          </div>
          <div class="stat-icon" :style="{ background: item.bg }">
            <el-icon :size="28" :color="item.color"><component :is="item.icon" /></el-icon>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content-row">
      <el-col :xs="24" :lg="14">
        <div class="panel">
          <div class="panel-header">
            <h3>最近档案</h3>
            <el-button text type="primary" @click="$router.push('/archives')">查看全部</el-button>
          </div>
          <el-table :data="recentArchives" stripe style="width: 100%" size="default"
                    empty-text="暂无数据">
            <el-table-column prop="archiveNo" label="档案编号" width="180" show-overflow-tooltip />
            <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
            <el-table-column prop="securityLevel" label="密级" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="securityTagType(row.securityLevel)" size="small">
                  {{ row.securityLevel }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="170">
              <template #default="{ row }">
                {{ formatTime(row.createTime) }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <el-col :xs="24" :lg="10">
        <div class="panel">
          <div class="panel-header">
            <h3>快捷操作</h3>
          </div>
          <div class="quick-actions">
            <div class="action-item" @click="$router.push('/archives')">
              <el-icon :size="24" color="#409eff"><Folder /></el-icon>
              <span>档案管理</span>
            </div>
            <div class="action-item" @click="$router.push('/my-borrows')">
              <el-icon :size="24" color="#67c23a"><Notebook /></el-icon>
              <span>我的借阅</span>
            </div>
            <div class="action-item" v-if="userStore.isAdmin" @click="$router.push('/categories')">
              <el-icon :size="24" color="#e6a23c"><Collection /></el-icon>
              <span>分类管理</span>
            </div>
            <div class="action-item" v-if="userStore.isAdmin" @click="$router.push('/users')">
              <el-icon :size="24" color="#f56c6c"><User /></el-icon>
              <span>用户管理</span>
            </div>
            <div class="action-item" @click="$router.push('/profile')">
              <el-icon :size="24" color="#909399"><UserFilled /></el-icon>
              <span>个人中心</span>
            </div>
            <div class="action-item" v-if="userStore.isAdmin" @click="$router.push('/borrows')">
              <el-icon :size="24" color="#6366f1"><Reading /></el-icon>
              <span>借阅审批</span>
            </div>
          </div>
        </div>

        <div class="panel" style="margin-top: 20px">
          <div class="panel-header">
            <h3>系统信息</h3>
          </div>
          <div class="sys-info">
            <div class="info-item">
              <span class="info-label">系统名称</span>
              <span class="info-value">电子档案管理系统</span>
            </div>
            <div class="info-item">
              <span class="info-label">技术栈</span>
              <span class="info-value">Spring Boot 3 + Vue 3</span>
            </div>
            <div class="info-item">
              <span class="info-label">数据库</span>
              <span class="info-value">MySQL 8.0</span>
            </div>
            <div class="info-item">
              <span class="info-label">当前角色</span>
              <el-tag :type="userStore.isAdmin ? 'danger' : 'info'" size="small">
                {{ userStore.isAdmin ? '管理员' : '普通用户' }}
              </el-tag>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getStats } from '@/api/dashboard'
import { getArchives } from '@/api/archive'
import dayjs from 'dayjs'

const userStore = useUserStore()
const stats = ref({})
const recentArchives = ref([])

const statCards = [
  { key: 'totalArchives', label: '档案总数', icon: 'Folder', color: '#409eff', bg: '#ecf5ff' },
  { key: 'activeArchives', label: '可用档案', icon: 'FolderChecked', color: '#67c23a', bg: '#f0f9eb' },
  { key: 'pendingBorrows', label: '待审批', icon: 'Clock', color: '#e6a23c', bg: '#fdf6ec' },
  { key: 'totalUsers', label: '用户数', icon: 'User', color: '#f56c6c', bg: '#fef0f0' },
]

const securityTagType = (level) => {
  const map = { '普通': 'info', '内部': '', '机密': 'warning', '绝密': 'danger' }
  return map[level] || 'info'
}

const formatTime = (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'

onMounted(async () => {
  try {
    const [statsRes, archivesRes] = await Promise.all([
      getStats(),
      getArchives({ page: 1, size: 5 })
    ])
    stats.value = statsRes.data
    recentArchives.value = archivesRes.data.records
  } catch (e) {
    // 拦截器已处理
  }
})
</script>

<style scoped>
.dashboard {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  font-size: 22px;
  color: #1a1a2e;
  margin-bottom: 4px;
}

.page-header p {
  color: #909399;
  font-size: 14px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  transition: transform 0.2s, box-shadow 0.2s;
  margin-bottom: 12px;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.stat-label {
  color: #909399;
  font-size: 13px;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a2e;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.panel {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.panel-header h3 {
  font-size: 16px;
  color: #1a1a2e;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px;
  border-radius: 10px;
  background: #f9fafb;
  cursor: pointer;
  transition: all 0.2s;
}

.action-item:hover {
  background: #ecf5ff;
  transform: translateY(-2px);
}

.action-item span {
  font-size: 13px;
  color: #606266;
}

.sys-info {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid #f5f5f5;
}

.info-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.info-label {
  color: #909399;
  font-size: 13px;
}

.info-value {
  color: #303133;
  font-size: 13px;
  font-weight: 500;
}
</style>
