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

      <el-table-column label="头像" width="60">
        <template slot-scope="{row}">
          <div class="user-avatar-cell">{{ row.username ? row.username[0].toUpperCase() : 'U' }}</div>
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

export default {
  name: 'UserList',
  components: { DataTable },
  data() {
    return {
      allList: [], loading: false, keyword: '',
      dialogVisible: false, saving: false,
      form: {}
    }
  },
  computed: {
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
    }
  }
}
</script>

<style lang="scss" scoped>
.user-avatar-cell {
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, $primary, $accent);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 13px;
}
</style>
