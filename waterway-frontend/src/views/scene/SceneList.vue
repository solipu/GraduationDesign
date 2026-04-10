<template>
  <div>
    <DataTable :data="list" :loading="loading" :total="total"
               :page="query.pageNum" :page-size="query.pageSize"
               selectable @selection-change="selected = $event"
               @page-change="q => { query.pageNum = q; updatePage() }"
               @size-change="q => { query.pageSize = q; query.pageNum = 1; updatePage() }">
      <template #filter>
        <el-input v-model="query.keyword" placeholder="搜索场景名称/编码"
                  prefix-icon="el-icon-search" clearable style="width:220px"
                  @input="handleSearch" @clear="handleSearch" />
      </template>
      <template #actions>
        <el-button type="primary" icon="el-icon-plus" @click="openDialog()">新建场景</el-button>
      </template>

      <el-table-column prop="name" label="场景名称" min-width="160" />
      <el-table-column prop="code" label="场景编码" width="140">
        <template slot-scope="{row}">
          <span style="font-family:var(--font-mono);font-size:12px;color:#8BA0C4">{{ row.code }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="location" label="地理位置" min-width="160" show-overflow-tooltip />
      <el-table-column label="坐标" width="180">
        <template slot-scope="{row}">
          <span style="font-family:var(--font-mono);font-size:11px;color:#4A6080">
            {{ row.longitude || '-' }}, {{ row.latitude || '-' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template slot-scope="{row}">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="mini">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="160">
        <template slot-scope="{row}">{{ row.createTime | formatDate }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right">
        <template slot-scope="{row}">
          <el-button type="text" size="mini" @click="openDialog(row)">编辑</el-button>
          <el-button type="text" size="mini" style="color:#FF4757"
                     @click="handleDelete(row)" v-if="isAdmin">删除</el-button>
        </template>
      </el-table-column>
    </DataTable>

    <!-- 编辑弹窗 -->
    <el-dialog :title="form.id ? '编辑场景' : '新建场景'" :visible.sync="dialogVisible" width="520px">
      <el-form :model="form" :rules="rules" ref="sceneForm" label-width="90px">
        <el-form-item label="场景名称" prop="name">
          <el-input v-model="form.name" placeholder="如：长江武汉段主航道" />
        </el-form-item>
        <el-form-item label="场景编码" prop="code">
          <el-input v-model="form.code" placeholder="如：CJ-WH-001" />
        </el-form-item>
        <el-form-item label="地理位置">
          <el-input v-model="form.location" placeholder="如：湖北省武汉市" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="经度">
              <el-input v-model="form.longitude" placeholder="如：114.298569" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度">
              <el-input v-model="form.latitude" placeholder="如：30.584354" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="场景描述">
          <el-input type="textarea" v-model="form.description" :rows="3" />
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
import { sceneApi } from '@/api'
import { mapGetters } from 'vuex'
import DataTable from '@/components/DataTable.vue'

const defaultForm = () => ({
  id: null, name: '', code: '', location: '',
  longitude: '', latitude: '', description: '', status: 1
})

export default {
  name: 'SceneList',
  components: { DataTable },
  data() {
    return {
      list: [],         // 当前页展示的数据
      allList: [],      // 全部数据（用于本地搜索）
      loading: false,
      total: 0,
      selected: [],
      query: { keyword: '', pageNum: 1, pageSize: 10 },
      dialogVisible: false,
      saving: false,
      form: defaultForm(),
      rules: {
        name: [{ required: true, message: '请输入场景名称', trigger: 'blur' }],
        code: [{ required: true, message: '请输入场景编码', trigger: 'blur' }]
      }
    }
  },
  computed: {
    ...mapGetters(['isAdmin']),
    // 根据关键字过滤后的完整列表
    filteredList() {
      if (!this.query.keyword) return this.allList
      const kw = this.query.keyword.toLowerCase()
      return this.allList.filter(item =>
          (item.name && item.name.toLowerCase().includes(kw)) ||
          (item.code && item.code.toLowerCase().includes(kw))
      )
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    // 从后端加载全部数据
    async loadData() {
      this.loading = true
      try {
        const res = await sceneApi.listAll()
        console.log('接口返回:', res)
        this.allList = res.data || []
        this.query.pageNum = 1
        this.updatePage()
      } catch (e) {
        this.$message.error('加载失败')
      } finally {
        this.loading = false
      }
    },

    // 搜索时重置到第一页
    handleSearch() {
      this.query.pageNum = 1
      this.updatePage()
    },

    // 根据当前页码和过滤结果截取展示数据
    updatePage() {
      const filtered = this.filteredList
      this.total = filtered.length
      const start = (this.query.pageNum - 1) * this.query.pageSize
      const end = start + this.query.pageSize
      this.list = filtered.slice(start, end)
    },

    openDialog(row = null) {
      this.form = row ? { ...row } : defaultForm()
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.sceneForm && this.$refs.sceneForm.clearValidate()
      })
    },

    handleSave() {
      this.$refs.sceneForm.validate(async valid => {
        if (!valid) return
        this.saving = true
        try {
          if (this.form.id) {
            await sceneApi.update(this.form.id, this.form)
            this.$message.success('更新成功')
          } else {
            await sceneApi.create(this.form)
            this.$message.success('创建成功')
          }
          this.dialogVisible = false
          this.loadData()
        } catch (e) {
          this.$message.error('操作失败')
        } finally {
          this.saving = false
        }
      })
    },

    handleDelete(row) {
      this.$confirm(`确定删除场景「${row.name}」？`, '警告', { type: 'warning' })
          .then(async () => {
            await sceneApi.delete(row.id)
            this.$message.success('删除成功')
            this.loadData()
          })
          .catch(() => {})
    }
  }
}
</script>