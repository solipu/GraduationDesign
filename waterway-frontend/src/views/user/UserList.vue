<template>
  <div>
    <DataTable :data="list" :loading="loading" :total="list.length">
      <template #filter>
        <el-input v-model="keyword" placeholder="搜索用户名/姓名"
                  prefix-icon="el-icon-search" clearable style="width:220px" />
      </template>
      <template #actions>
        <el-button type="primary" icon="el-icon-plus" @click="openCreate">新建用户</el-button>
      </template>

      <el-table-column label="头像" width="80">
        <template slot-scope="{row}">
          <div class="avatar-wrapper" @click="openAvatarUpload(row)">
            <img v-if="row.avatar" :src="getAvatarUrl(row.avatar)" class="user-avatar" />
            <div v-else class="user-avatar-cell">{{ row.username ? row.username[0].toUpperCase() : 'U' }}</div>
            <div class="avatar-overlay">
              <i class="el-icon-camera"></i>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="username" label="用户名" width="130">
        <template slot-scope="{row}">
          <span style="font-family:var(--font-mono);color:#4C97FF">{{ row.username }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="realName" label="真实姓名" width="120" />
      <el-table-column prop="email" label="邮箱" min-width="180" />
      <el-table-column prop="role" label="角色" width="100">
        <template slot-scope="{row}">
          <el-tag :type="row.role === 'ADMIN' ? 'warning' : 'info'" size="mini">
            {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template slot-scope="{row}">
          <el-switch :value="row.status === 1" @change="toggleStatus(row)" />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="注册时间" width="150">
        <template slot-scope="{row}">{{ row.createTime | formatDate }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template slot-scope="{row}">
          <el-button type="text" size="mini" @click="openEdit(row)">编辑</el-button>
          <el-button type="text" size="mini" style="color:#FF4757" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </DataTable>

    <!-- 头像上传弹窗 -->
    <el-dialog title="上传头像" :visible.sync="avatarDialogVisible" width="400px">
      <div class="avatar-upload-container">
        <el-upload
          class="avatar-uploader"
          action="#"
          :auto-upload="false"
          :show-file-list="false"
          :before-upload="beforeAvatarUpload"
          :on-change="handleAvatarChange"
          accept=".jpg,.jpeg,.png,.gif">
          <img v-if="tempAvatarUrl" :src="tempAvatarUrl" class="avatar-preview" />
          <i v-else class="el-icon-plus avatar-uploader-icon"></i>
        </el-upload>
        <div class="upload-tip">支持 JPG/PNG/GIF 格式，文件大小不超过 2MB</div>
      </div>
      <div slot="footer">
        <el-button @click="avatarDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploadingAvatar" @click="submitAvatarUpload">确定</el-button>
      </div>
    </el-dialog>

    <!-- 编辑/创建弹窗 -->
    <el-dialog :title="form.id ? '编辑用户' : '新建用户'" :visible.sync="dialogVisible" width="460px">
      <el-form :model="form" ref="userForm" label-width="80px">
        <el-form-item label="用户名" :rules="[{ required: true }]">
          <el-input v-model="form.username" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="初始密码" :rules="[{ required: true }]">
          <el-input type="password" v-model="form.rawPassword" show-password />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width:100%">
            <el-option label="普通用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0"
                     active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { userApi, authApi } from '@/api'
import DataTable from '@/components/DataTable.vue'
import { mapGetters, mapActions } from 'vuex'

export default {
  name: 'UserList',
  components: { DataTable },
  data() {
    return {
      allList: [], loading: false, keyword: '',
      dialogVisible: false, saving: false,
      form: {},
      avatarDialogVisible: false,
      uploadingAvatar: false,
      currentUserId: null,
      tempAvatarFile: null,
      tempAvatarUrl: ''
    }
  },
  computed: {
    ...mapGetters(['userInfo']),
    list() {
      if (!this.keyword) return this.allList
      const kw = this.keyword.toLowerCase()
      return this.allList.filter(u =>
        (u.username || '').toLowerCase().includes(kw) ||
        (u.realName || '').toLowerCase().includes(kw)
      )
    }
  },
  mounted() { this.loadData() },
  methods: {
    async loadData() {
      this.loading = true
      try { const r = await userApi.list(); this.allList = r.data || [] }
      finally { this.loading = false }
    },
    openCreate() {
      this.form = { username: '', rawPassword: '', realName: '', email: '', phone: '', role: 'USER', status: 1 }
      this.dialogVisible = true
    },
    openEdit(row) {
      this.form = { ...row }
      this.dialogVisible = true
    },
    async handleSave() {
      this.saving = true
      try {
        if (this.form.id) {
          await userApi.update(this.form.id, this.form)
        } else {
          await authApi.register(this.form, this.form.rawPassword)
        }
        this.$message.success(this.form.id ? '更新成功' : '创建成功')
        this.dialogVisible = false
        this.loadData()
      } finally { this.saving = false }
    },
    async toggleStatus(row) {
      const newStatus = row.status === 1 ? 0 : 1
      await userApi.toggleStatus(row.id, newStatus)
      row.status = newStatus
      this.$message.success(newStatus === 1 ? '已启用' : '已禁用')
    },
    handleDelete(row) {
      this.$confirm(`确定删除用户「${row.username}」？`, '警告', { type: 'warning' })
        .then(async () => { await userApi.delete(row.id); this.$message.success('删除成功'); this.loadData() })
        .catch(() => {})
    },
    
    // ========== 头像上传 ==========
    getAvatarUrl(avatarPath) {
      if (!avatarPath) return ''
      if (avatarPath.startsWith('http')) return avatarPath
      return '/api' + avatarPath
    },
    
    openAvatarUpload(row) {
      this.currentUserId = row.id
      this.tempAvatarFile = null
      this.tempAvatarUrl = row.avatar ? this.getAvatarUrl(row.avatar) : ''
      this.avatarDialogVisible = true
    },
    
    beforeAvatarUpload(file) {
      const isImage = ['image/jpeg', 'image/png', 'image/gif'].includes(file.type)
      const isLt2M = file.size / 1024 / 1024 < 2
      
      if (!isImage) {
        this.$message.error('只能上传 JPG/PNG/GIF 格式的图片！')
        return false
      }
      if (!isLt2M) {
        this.$message.error('图片大小不能超过 2MB！')
        return false
      }
      return true
    },
    
    handleAvatarChange(file) {
      this.tempAvatarFile = file.raw
      this.tempAvatarUrl = URL.createObjectURL(file.raw)
    },
    
    async submitAvatarUpload() {
      if (!this.tempAvatarFile) {
        this.$message.warning('请选择要上传的头像')
        return
      }
      
      this.uploadingAvatar = true
      try {
        const formData = new FormData()
        formData.append('file', this.tempAvatarFile)
        
        const response = await userApi.uploadAvatar(this.currentUserId, formData)
        const avatarPath = response.data // 后端返回的头像路径，如：/uploads/avatars/xxx.jpg
        this.$message.success('头像上传成功')
        this.avatarDialogVisible = false
        
        // 更新列表中的头像
        const updatedUser = this.allList.find(u => u.id === this.currentUserId)
        if (updatedUser) {
          updatedUser.avatar = avatarPath
        }
        
        // 同步更新当前登录用户的 Vuex 信息
        if (this.userInfo && this.userInfo.id === this.currentUserId) {
          const updatedUserInfo = { ...this.userInfo, avatar: avatarPath }
          this.$store.commit('SET_USER_INFO', updatedUserInfo)
          console.log('已更新右上角头像:', updatedUserInfo)
        }
      } catch (e) {
        this.$message.error('头像上传失败：' + (e.response?.data?.message || e.message))
      } finally {
        this.uploadingAvatar = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.user-avatar-cell {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, $primary, $accent);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 14px;
}

.avatar-wrapper {
  position: relative;
  width: 40px;
  height: 40px;
  cursor: pointer;
  border-radius: 50%;
  overflow: hidden;
  
  &:hover .avatar-overlay {
    opacity: 1;
  }
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid $border-color;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  
  i {
    color: #fff;
    font-size: 18px;
  }
}

.avatar-upload-container {
  text-align: center;
  padding: 20px 0;
}

.avatar-uploader {
  display: inline-block;
  
  ::v-deep .el-upload {
    border: 2px dashed $border-color;
    border-radius: 50%;
    width: 150px;
    height: 150px;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      border-color: $primary;
    }
  }
}

.avatar-preview {
  width: 150px;
  height: 150px;
  object-fit: cover;
  border-radius: 50%;
}

.avatar-uploader-icon {
  font-size: 48px;
  color: $text-muted;
  line-height: 150px;
  text-align: center;
}

.upload-tip {
  margin-top: 12px;
  font-size: 12px;
  color: $text-muted;
}
</style>
