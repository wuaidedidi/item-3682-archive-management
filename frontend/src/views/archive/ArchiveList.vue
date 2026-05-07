<template>
  <div class="page-container">
    <div class="page-header">
      <h2>档案管理</h2>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="标题">
          <el-input v-model="query.title" placeholder="搜索档案标题" clearable @clear="loadData"
                    @keyup.enter="loadData" style="width: 200px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-tree-select v-model="query.categoryId" :data="categoryTree" :props="{ label: 'name', value: 'id', children: 'children' }"
                          placeholder="全部分类" clearable check-strictly style="width: 180px" />
        </el-form-item>
        <el-form-item label="密级">
          <el-select v-model="query.securityLevel" placeholder="全部" clearable style="width: 120px">
            <el-option label="普通" value="普通" />
            <el-option label="内部" value="内部" />
            <el-option label="机密" value="机密" />
            <el-option label="绝密" value="绝密" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">搜索</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button v-if="userStore.isAdmin" type="primary" :icon="Plus" @click="openDialog()">
        新建档案
      </el-button>
    </div>

    <div class="table-container">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%" empty-text="暂无数据">
        <el-table-column prop="archiveNo" label="档案编号" width="180" show-overflow-tooltip />
        <el-table-column prop="title" label="档案标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="120" show-overflow-tooltip />
        <el-table-column prop="securityLevel" label="密级" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="securityTagType(row.securityLevel)" size="small">
              {{ row.securityLevel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="fileName" label="附件" width="140" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.fileName" class="file-link" @click="handleDownload(row)">
              <el-icon><Document /></el-icon> {{ row.fileName }}
            </span>
            <span v-else style="color: #c0c4cc">无附件</span>
          </template>
        </el-table-column>
        <el-table-column prop="creatorName" label="创建人" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="handleView(row)">详情</el-button>
            <el-button text type="primary" size="small" @click="handleBorrow(row)"
                       :disabled="row.status !== 1">借阅</el-button>
            <template v-if="userStore.isAdmin">
              <el-button text type="primary" size="small" @click="openDialog(row)">编辑</el-button>
              <el-button text type="danger" size="small" @click="handleDelete(row)">删除</el-button>
            </template>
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

    <!-- 新建/编辑对话框 -->
    <el-dialog :title="editingId ? '编辑档案' : '新建档案'" v-model="dialogVisible" width="600px"
               destroy-on-close :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入档案标题" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-tree-select v-model="form.categoryId" :data="categoryTree"
                          :props="{ label: 'name', value: 'id', children: 'children' }"
                          placeholder="请选择分类" check-strictly style="width: 100%" />
        </el-form-item>
        <el-form-item label="密级" prop="securityLevel">
          <el-select v-model="form.securityLevel" placeholder="请选择密级" style="width: 100%">
            <el-option label="普通" value="普通" />
            <el-option label="内部" value="内部" />
            <el-option label="机密" value="机密" />
            <el-option label="绝密" value="绝密" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入档案描述" />
        </el-form-item>
        <el-form-item label="附件">
          <el-upload ref="uploadRef" :auto-upload="false" :limit="1" :on-change="handleFileChange"
                     :on-remove="handleFileRemove" accept=".pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.txt,.zip,.rar,.jpg,.png">
            <el-button type="primary" plain>选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">支持 PDF、Office、图片、压缩包等，最大 50MB</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog title="档案详情" v-model="detailVisible" width="600px">
      <el-descriptions :column="2" border v-if="currentArchive">
        <el-descriptions-item label="档案编号">{{ currentArchive.archiveNo }}</el-descriptions-item>
        <el-descriptions-item label="密级">
          <el-tag :type="securityTagType(currentArchive.securityLevel)" size="small">
            {{ currentArchive.securityLevel }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="档案标题" :span="2">{{ currentArchive.title }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ currentArchive.categoryName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(currentArchive.status)" size="small">
            {{ statusText(currentArchive.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ currentArchive.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="附件">
          <span v-if="currentArchive.fileName" class="file-link" @click="handleDownload(currentArchive)">
            {{ currentArchive.fileName }}
          </span>
          <span v-else>无</span>
        </el-descriptions-item>
        <el-descriptions-item label="文件大小">
          {{ currentArchive.fileSize ? formatFileSize(currentArchive.fileSize) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建人">{{ currentArchive.creatorName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(currentArchive.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 借阅对话框 -->
    <el-dialog title="申请借阅" v-model="borrowVisible" width="500px" :close-on-click-modal="false">
      <el-form ref="borrowFormRef" :model="borrowForm" :rules="borrowRules" label-width="100px">
        <el-form-item label="档案标题">
          <el-input :model-value="borrowingArchive?.title" disabled />
        </el-form-item>
        <el-form-item label="归还日期" prop="expectedReturnDate">
          <el-date-picker v-model="borrowForm.expectedReturnDate" type="date" placeholder="选择归还日期"
                          value-format="YYYY-MM-DD" :disabled-date="(d) => d < new Date()"
                          style="width: 100%" />
        </el-form-item>
        <el-form-item label="借阅目的" prop="purpose">
          <el-input v-model="borrowForm.purpose" type="textarea" :rows="3" placeholder="请输入借阅目的" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="borrowVisible = false">取消</el-button>
        <el-button type="primary" :loading="borrowSubmitting" @click="submitBorrow">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, Refresh, Plus, Document } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getArchives, createArchive, updateArchive, deleteArchive } from '@/api/archive'
import { getCategoryTree } from '@/api/category'
import { createBorrow } from '@/api/borrow'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const userStore = useUserStore()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryTree = ref([])
const query = ref({ page: 1, size: 10, title: '', categoryId: null, securityLevel: '' })

const dialogVisible = ref(false)
const editingId = ref(null)
const formRef = ref(null)
const uploadRef = ref(null)
const submitting = ref(false)
const selectedFile = ref(null)

const form = ref({ title: '', categoryId: null, securityLevel: '普通', description: '' })
const formRules = {
  title: [{ required: true, message: '请输入档案标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
}

const detailVisible = ref(false)
const currentArchive = ref(null)

const borrowVisible = ref(false)
const borrowingArchive = ref(null)
const borrowFormRef = ref(null)
const borrowSubmitting = ref(false)
const borrowForm = ref({ expectedReturnDate: '', purpose: '' })
const borrowRules = {
  expectedReturnDate: [{ required: true, message: '请选择归还日期', trigger: 'change' }],
  purpose: [{ required: true, message: '请输入借阅目的', trigger: 'blur' }],
}

const securityTagType = (level) => ({ '普通': 'info', '内部': '', '机密': 'warning', '绝密': 'danger' }[level] || 'info')
const statusTagType = (s) => ({ 0: 'danger', 1: 'success', 2: 'warning' }[s] || 'info')
const statusText = (s) => ({ 0: '已禁用', 1: '正常', 2: '借出中' }[s] || '未知')
const formatTime = (t) => t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '-'
const formatFileSize = (bytes) => {
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1048576) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / 1048576).toFixed(1) + ' MB'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getArchives(query.value)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (e) {} finally { loading.value = false }
}

const loadCategories = async () => {
  try {
    const res = await getCategoryTree()
    categoryTree.value = res.data
  } catch (e) {}
}

const resetQuery = () => {
  query.value = { page: 1, size: 10, title: '', categoryId: null, securityLevel: '' }
  loadData()
}

const openDialog = (row = null) => {
  if (row) {
    editingId.value = row.id
    form.value = { title: row.title, categoryId: row.categoryId, securityLevel: row.securityLevel, description: row.description }
  } else {
    editingId.value = null
    form.value = { title: '', categoryId: null, securityLevel: '普通', description: '' }
  }
  selectedFile.value = null
  dialogVisible.value = true
}

const handleFileChange = (file) => { selectedFile.value = file.raw }
const handleFileRemove = () => { selectedFile.value = null }

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const fd = new FormData()
    fd.append('data', new Blob([JSON.stringify(form.value)], { type: 'application/json' }))
    if (selectedFile.value) fd.append('file', selectedFile.value)

    if (editingId.value) {
      await updateArchive(editingId.value, fd)
      ElMessage.success('更新成功')
    } else {
      await createArchive(fd)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {} finally { submitting.value = false }
}

const handleView = (row) => {
  currentArchive.value = row
  detailVisible.value = true
}

const handleDownload = async (row) => {
  if (!row.fileUrl) return
  try {
    const token = localStorage.getItem('token')
    const link = document.createElement('a')
    link.href = `/api/archives/download/${row.id}`
    link.setAttribute('download', row.fileName)
    const response = await fetch(`/api/archives/download/${row.id}`, {
      headers: { Authorization: `Bearer ${token}` }
    })
    const blob = await response.blob()
    link.href = URL.createObjectURL(blob)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(link.href)
  } catch (e) {
    ElMessage.error('下载失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除档案「${row.title}」吗？`, '确认删除', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    try {
      await deleteArchive(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (e) {}
  }).catch(() => {})
}

const handleBorrow = (row) => {
  borrowingArchive.value = row
  borrowForm.value = { expectedReturnDate: '', purpose: '' }
  borrowVisible.value = true
}

const submitBorrow = async () => {
  const valid = await borrowFormRef.value?.validate().catch(() => false)
  if (!valid) return

  borrowSubmitting.value = true
  try {
    await createBorrow({
      archiveId: borrowingArchive.value.id,
      expectedReturnDate: borrowForm.value.expectedReturnDate,
      purpose: borrowForm.value.purpose
    })
    ElMessage.success('借阅申请已提交')
    borrowVisible.value = false
    loadData()
  } catch (e) {} finally { borrowSubmitting.value = false }
}

onMounted(() => {
  loadData()
  loadCategories()
})
</script>

<style scoped>
.page-container { animation: fadeIn 0.3s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }

.page-header { margin-bottom: 20px; }
.page-header h2 { font-size: 22px; color: #1a1a2e; }

.search-bar {
  background: #fff;
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 16px;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}

.search-form { flex: 1; }

.table-container {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}

.pagination-bar {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.file-link {
  color: #409eff;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
}

.file-link:hover { text-decoration: underline; }
</style>
