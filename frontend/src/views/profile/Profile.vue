<template>
  <div class="page-container">
    <div class="page-header">
      <h2>个人中心</h2>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :lg="8">
        <div class="profile-card">
          <div class="profile-avatar">
            <el-avatar :size="80" class="avatar-circle">
              {{ userStore.nickname?.charAt(0) || 'U' }}
            </el-avatar>
          </div>
          <h3 class="profile-name">{{ userStore.nickname }}</h3>
          <el-tag :type="userStore.isAdmin ? 'danger' : 'info'" size="default">
            {{ userStore.isAdmin ? '管理员' : '普通用户' }}
          </el-tag>
          <div class="profile-info">
            <div class="info-row">
              <el-icon><User /></el-icon>
              <span>{{ userStore.userInfo?.username }}</span>
            </div>
            <div class="info-row">
              <el-icon><Message /></el-icon>
              <span>{{ userStore.userInfo?.email || '未设置' }}</span>
            </div>
            <div class="info-row">
              <el-icon><Phone /></el-icon>
              <span>{{ userStore.userInfo?.phone || '未设置' }}</span>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :lg="16">
        <el-tabs v-model="activeTab" class="profile-tabs">
          <el-tab-pane label="基本信息" name="info">
            <div class="tab-content">
              <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules"
                       label-width="80px" style="max-width: 500px">
                <el-form-item label="用户名">
                  <el-input :model-value="userStore.userInfo?.username" disabled />
                </el-form-item>
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="profileForm.email" placeholder="请输入邮箱（选填）" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="profileForm.phone" placeholder="请输入手机号（选填）" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="profileLoading" @click="handleProfileSubmit">
                    保存修改
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-tab-pane>

          <el-tab-pane label="修改密码" name="password">
            <div class="tab-content">
              <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules"
                       label-width="100px" style="max-width: 500px">
                <el-form-item label="当前密码" prop="oldPassword">
                  <el-input v-model="passwordForm.oldPassword" type="password"
                            placeholder="请输入当前密码" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="passwordForm.newPassword" type="password"
                            placeholder="请输入新密码" show-password />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="passwordForm.confirmPassword" type="password"
                            placeholder="请再次输入新密码" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="passwordLoading" @click="handlePasswordSubmit">
                    修改密码
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { User, Message, Phone } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { updateProfile, updatePassword } from '@/api/user'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('info')

const profileFormRef = ref(null)
const profileLoading = ref(false)
const profileForm = ref({ nickname: '', email: '', phone: '' })

const validateEmail = (rule, value, callback) => {
  if (!value) { callback(); return }
  if (!/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(value)) {
    callback(new Error('请输入正确的邮箱地址'))
  } else { callback() }
}

const validatePhone = (rule, value, callback) => {
  if (!value) { callback(); return }
  if (!/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入正确的手机号'))
  } else { callback() }
}

const profileRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [{ validator: validateEmail, trigger: 'blur' }],
  phone: [{ validator: validatePhone, trigger: 'blur' }],
}

const passwordFormRef = ref(null)
const passwordLoading = ref(false)
const passwordForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const validateConfirm = (rule, value, callback) => {
  if (value !== passwordForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else { callback() }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ],
}

const handleProfileSubmit = async () => {
  const valid = await profileFormRef.value?.validate().catch(() => false)
  if (!valid) return

  profileLoading.value = true
  try {
    await updateProfile(profileForm.value)
    ElMessage.success('个人信息更新成功')
    await userStore.fetchUserInfo()
  } catch (e) {} finally { profileLoading.value = false }
}

const handlePasswordSubmit = async () => {
  const valid = await passwordFormRef.value?.validate().catch(() => false)
  if (!valid) return

  passwordLoading.value = true
  try {
    await updatePassword({
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
    setTimeout(() => {
      userStore.logout()
      router.push('/login')
    }, 1500)
  } catch (e) {} finally { passwordLoading.value = false }
}

onMounted(() => {
  if (userStore.userInfo) {
    profileForm.value = {
      nickname: userStore.userInfo.nickname || '',
      email: userStore.userInfo.email || '',
      phone: userStore.userInfo.phone || ''
    }
  }
})
</script>

<style scoped>
.page-container { animation: fadeIn 0.3s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
.page-header { margin-bottom: 20px; }
.page-header h2 { font-size: 22px; color: #1a1a2e; }

.profile-card {
  background: #fff;
  border-radius: 12px;
  padding: 32px 24px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  margin-bottom: 20px;
}

.profile-avatar { margin-bottom: 16px; }

.avatar-circle {
  background: linear-gradient(135deg, #409eff, #337ecc);
  color: #fff;
  font-size: 32px;
  font-weight: 600;
}

.profile-name {
  font-size: 20px;
  color: #1a1a2e;
  margin-bottom: 12px;
}

.profile-info {
  margin-top: 24px;
  text-align: left;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;
  color: #606266;
  font-size: 14px;
}

.info-row:last-child { border-bottom: none; }

.profile-tabs {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}

.tab-content { padding: 20px 0; }

:deep(.el-tabs__nav-wrap::after) { display: none; }
:deep(.el-tabs__header) { margin-bottom: 0; }
</style>
