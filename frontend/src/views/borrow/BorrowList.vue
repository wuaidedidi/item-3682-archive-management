<template>
  <div class="page-container">
    <div class="page-header">
      <h2>借阅管理</h2>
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
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%" empty-text="暂无数据">
        <el-table-column prop="archiveNo" label="档案编号" width="180" show-overflow-tooltip />
        <el-table-column prop="archiveTitle" label="档案标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="borrowerName" label="借阅人" width="100" />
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
        <el-table-column prop="approverName" label="审批人" width="100">
          <template #default="{ row }">{{ row.approverName || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" text type="success" size="small"
                       @click="handleApprove(row, true)">批准</el-button>
            <el-button v-if="row.status === 0" text type="danger" size="small"
                       @click="handleApprove(row, false)">拒绝</el-button>
            <el-button v-if="row.status === 1" text type="primary" size="small"
                       @click="handleReturn(row)">确认归还</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-bar">
        <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
                       :total="total" :page-sizes="[10, 20, 50]"
                       layout="total, sizes, prev, pager, next, jumper"
                       @size-change="loadData" @current-change="loadData" />
      </div>
    </div>

    <!-- 审批备注对话框 -->
    <el-dialog title="审批备注" v-model="remarkVisible" width="450px" :close-on-click-modal="false">
      <el-form label-width="80px">
        <el-form-item label="备注">
          <el-input v-model="remarkText" type="textarea" :rows="3" placeholder="请输入审批备注（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="remarkVisible = false">取消</el-button>
        <el-button type="primary" :loading="approving" @click="submitApprove">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getBorrows, approveBorrow, returnBorrow } from '@/api/borrow'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = ref({ page: 1, size: 10, archiveTitle: '', status: null })

const remarkVisible = ref(false)
const remarkText = ref('')
const approving = ref(false)
const currentRecord = ref(null)
const currentApproved = ref(false)

const borrowStatusType = (s) => ({ 0: 'warning', 1: 'primary', 2: 'success', 3: 'danger' }[s] || 'info')
const borrowStatusText = (s) => ({ 0: '待审批', 1: '已借出', 2: '已归还', 3: '已拒绝' }[s] || '未知')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getBorrows(query.value)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (e) {} finally { loading.value = false }
}

const resetQuery = () => {
  query.value = { page: 1, size: 10, archiveTitle: '', status: null }
  loadData()
}

const handleApprove = (row, approved) => {
  currentRecord.value = row
  currentApproved.value = approved
  remarkText.value = ''
  remarkVisible.value = true
}

const submitApprove = async () => {
  approving.value = true
  try {
    await approveBorrow(currentRecord.value.id, {
      approved: currentApproved.value,
      remark: remarkText.value
    })
    ElMessage.success(currentApproved.value ? '已批准借阅' : '已拒绝借阅')
    remarkVisible.value = false
    loadData()
  } catch (e) {} finally { approving.value = false }
}

const handleReturn = (row) => {
  ElMessageBox.confirm('确认该档案已归还？', '确认归还', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'info'
  }).then(async () => {
    try {
      await returnBorrow(row.id)
      ElMessage.success('归还成功')
      loadData()
    } catch (e) {}
  }).catch(() => {})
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
