<template>
  <div class="page-container">
    <div class="page-header">
      <h2>我的借阅</h2>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="档案标题">
          <el-input v-model="query.archiveTitle" placeholder="搜索档案标题" clearable
                    @clear="loadData" @keyup.enter="loadData" style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 130px">
            <el-option label="待审批" :value="0" />
            <el-option label="已借出" :value="1" />
            <el-option label="已归还" :value="2" />
            <el-option label="已拒绝" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">搜索</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-container">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%" empty-text="暂无借阅记录">
        <el-table-column prop="archiveNo" label="档案编号" width="180" show-overflow-tooltip />
        <el-table-column prop="archiveTitle" label="档案标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="borrowDate" label="借阅日期" width="120" />
        <el-table-column prop="expectedReturnDate" label="应还日期" width="120" />
        <el-table-column prop="actualReturnDate" label="实际归还" width="120">
          <template #default="{ row }">{{ row.actualReturnDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="purpose" label="借阅目的" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="borrowStatusType(row.status)" size="small">
              {{ borrowStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="审批备注" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">{{ row.remark || '-' }}</template>
        </el-table-column>
      </el-table>

      <div class="pagination-bar">
        <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
                       :total="total" :page-sizes="[10, 20, 50]"
                       layout="total, sizes, prev, pager, next, jumper"
                       @size-change="loadData" @current-change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getMyBorrows } from '@/api/borrow'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = ref({ page: 1, size: 10, archiveTitle: '', status: null })

const borrowStatusType = (s) => ({ 0: 'warning', 1: 'primary', 2: 'success', 3: 'danger' }[s] || 'info')
const borrowStatusText = (s) => ({ 0: '待审批', 1: '已借出', 2: '已归还', 3: '已拒绝' }[s] || '未知')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMyBorrows(query.value)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (e) {} finally { loading.value = false }
}

const resetQuery = () => {
  query.value = { page: 1, size: 10, archiveTitle: '', status: null }
  loadData()
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { animation: fadeIn 0.3s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
.page-header { margin-bottom: 20px; }
.page-header h2 { font-size: 22px; color: #1a1a2e; }
.search-bar {
  background: #fff; padding: 20px; border-radius: 12px; margin-bottom: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}
.table-container {
  background: #fff; border-radius: 12px; padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}
.pagination-bar { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
