<template>
  <div>
    <!-- 统计图表 -->
    <div class="ww-card" style="margin-bottom:20px">
      <div style="font-family:var(--font-display);font-size:14px;color:#8BA0C4;margin-bottom:16px;letter-spacing:.05em">
        <span style="display:inline-block;width:8px;height:8px;background:#FF6B2B;border-radius:50%;margin-right:8px"></span>
        分析结果统计
      </div>
      <v-chart :option="chartOption" style="height:220px" autoresize />
    </div>

    <DataTable :data="list" :loading="loading" :total="total"
               :page="query.pageNum" :page-size="query.pageSize"
               @page-change="onPageChange"
               @size-change="onSizeChange">
      <template #filter>
        <el-select v-model="query.sceneId" placeholder="选择场景" clearable style="width:150px" @change="handleSceneChange">
          <el-option v-for="s in scenes" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
        <el-select v-model="query.dataType" placeholder="数据类型" clearable style="width:130px" @change="loadData">
          <el-option label="光学数据" value="OPTICAL" />
          <el-option label="声学数据" value="ACOUSTIC" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索文件名/模型名称"
                  prefix-icon="el-icon-search" clearable style="width:200px" @keyup.enter.native="loadData" />
        <el-button type="primary" icon="el-icon-search" @click="loadData">搜索</el-button>
      </template>

      <template #actions>
        <el-button type="primary" icon="el-icon-plus" @click="createVisible = true">新建分析结果</el-button>
      </template>

      <el-table-column prop="dataType" label="数据类型" width="100">
        <template slot-scope="{row}">
          <span :class="row.dataType === 'OPTICAL' ? 'tag-optical' : 'tag-acoustic'">
            {{ row.dataType === 'OPTICAL' ? '光学' : '声学' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="fileName" label="源文件" width="180" show-overflow-tooltip>
        <template slot-scope="{row}">
          <span style="color:#8BA0C4;font-size:12px">{{ row.fileName || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="resultType" label="分析类型" width="130">
        <template slot-scope="{row}">
          <span class="tag-analysis">{{ resultTypeMap[row.resultType] || row.resultType }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="sceneName" label="场景" width="140" />
      <el-table-column prop="modelName" label="模型" width="130" />
      <el-table-column label="置信度" width="100">
        <template slot-scope="{row}">
          <div v-if="row.confidence != null" style="display:flex;align-items:center;gap:6px">
            <el-progress :percentage="Math.round(row.confidence * 100)" :stroke-width="4"
                         :show-text="false" style="flex:1" />
            <span style="font-family:var(--font-mono);font-size:11px;color:#8BA0C4">
              {{ (row.confidence * 100).toFixed(1) }}%
            </span>
          </div>
          <span v-else style="color:#4A6080">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template slot-scope="{row}">
          <el-tag :type="statusType(row.status)" size="mini">{{ statusMap[row.status] || row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="analyzeTime" label="分析时间" width="150">
        <template slot-scope="{row}">{{ row.analyzeTime | formatDate }}</template>
      </el-table-column>
      <el-table-column label="结果预览" width="80">
        <template slot-scope="{row}">
          <el-button v-if="row.resultImagePath" type="text" size="mini"
                     @click="viewResult(row)">查看图</el-button>
          <el-button v-else-if="row.resultData" type="text" size="mini" @click="viewResult(row)">查看JSON</el-button>
          <span v-else style="color:#4A6080">-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80" fixed="right">
        <template slot-scope="{row}">
          <el-button type="text" size="mini" style="color:#FF4757" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </DataTable>

    <!-- 结果详情弹窗 -->
    <el-dialog :title="resultRow && resultTypeMap[resultRow.resultType]" :visible.sync="resultVisible"
               width="640px" @close="resultVisible = false; resultRow = null">
      <div v-if="resultRow">
        <img v-if="resultRow.resultImagePath"
             :src="'/api/file/preview?path=' + resultRow.resultImagePath"
             style="max-width:100%;border-radius:8px;margin-bottom:16px;display:block" />
        <pre v-if="resultRow.resultData" class="result-json">{{ prettyJson(resultRow.resultData) }}</pre>
      </div>
    </el-dialog>

    <!-- 新建分析结果弹窗 -->
    <el-dialog title="新建分析结果" :visible.sync="createVisible" width="520px">
      <el-form :model="createForm" ref="createForm" label-width="90px">
        <el-form-item label="数据类型" required>
          <el-select v-model="createForm.dataType" style="width:100%">
            <el-option label="光学数据 (OPTICAL)" value="OPTICAL" />
            <el-option label="声学数据 (ACOUSTIC)" value="ACOUSTIC" />
          </el-select>
        </el-form-item>
        <el-form-item label="数据ID" required>
          <el-input v-model.number="createForm.dataId" placeholder="光学/声学数据的ID" />
        </el-form-item>
        <el-form-item label="所属场景">
          <el-select v-model="createForm.sceneId" style="width:100%" clearable>
            <el-option v-for="s in scenes" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="分析类型" required>
          <el-select v-model="createForm.resultType" style="width:100%">
            <el-option v-for="(v,k) in resultTypeMap" :key="k" :label="v" :value="k" />
          </el-select>
        </el-form-item>
        <el-form-item label="模型名称">
          <el-input v-model="createForm.modelName" placeholder="如：YOLOv8" />
        </el-form-item>
        <el-form-item label="模型版本">
          <el-input v-model="createForm.modelVersion" placeholder="如：v8.0.0" />
        </el-form-item>
        <el-form-item label="置信度">
          <el-slider v-model="confidenceSlider" :min="0" :max="100" show-input />
        </el-form-item>
        <el-form-item label="结果数据">
          <el-input type="textarea" v-model="createForm.resultData" :rows="4" placeholder='{"targets":[], ...}' />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleCreate">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { analysisApi, sceneApi } from '@/api'
import DataTable from '@/components/DataTable.vue'

export default {
  name: 'AnalysisList',
  components: { DataTable },
  data() {
    return {
      list: [], loading: false, total: 0, scenes: [],
      query: { sceneId: null, dataType: '', keyword: '', pageNum: 1, pageSize: 10 },
      statsByType: [],
      resultRow: null,
      resultVisible: false,
      createVisible: false, saving: false, confidenceSlider: 95,
      createForm: { dataType: 'OPTICAL', dataId: null, sceneId: null, resultType: 'TARGET_DETECT', modelName: '', modelVersion: '', resultData: '' },
      resultTypeMap: {
        TARGET_DETECT: '目标检测',
        CLASSIFY: '图像分类',
        SEGMENT: '语义分割',
        TRACK: '目标追踪',
        ANOMALY: '异常检测',
        DENOISING: '降噪处理'
      },
      statusMap: { COMPLETED: '完成', PENDING: '待处理', RUNNING: '处理中', FAILED: '失败' }
    }
  },
  computed: {
    chartOption() {
      return {
        backgroundColor: 'transparent',
        tooltip: { trigger: 'axis', backgroundColor: '#162035', borderColor: '#1E3A5F', textStyle: { color: '#E8F0FE' } },
        grid: { top: 10, right: 20, bottom: 30, left: 90 },
        xAxis: { type: 'value', axisLabel: { color: '#8BA0C4' }, splitLine: { lineStyle: { color: '#1E2D47' } } },
        yAxis: { type: 'category', data: this.statsByType.map(d => this.resultTypeMap[d.type] || d.type),
          axisLabel: { color: '#8BA0C4', fontSize: 12 } },
        series: [{
          type: 'bar', data: this.statsByType.map(d => d.count),
          barMaxWidth: 28, barBorderRadius: [0, 4, 4, 0],
          itemStyle: { color: { type: 'linear', x: 0, y: 0, x2: 1, y2: 0,
            colorStops: [{ offset: 0, color: '#E55A1F' }, { offset: 1, color: '#FF8C55' }] } }
        }]
      }
    }
  },
  mounted() { this.loadScenes(); this.loadData(); this.loadStats() },
  methods: {
    async loadScenes() { const r = await sceneApi.list(); this.scenes = r.data || [] },
    handleSceneChange() {
      // 场景改变时，重置页码
      this.query.pageNum = 1
      this.loadData()
    },
    onPageChange(p) { this.query.pageNum = p; this.loadData() },
    onSizeChange(s) { this.query.pageSize = s; this.query.pageNum = 1; this.loadData() },
    async loadData() {
      this.loading = true
      try {
        const params = {
          pageNum: this.query.pageNum,
          pageSize: this.query.pageSize
        }
        // 只有值存在且不为空字符串时才添加参数
        if (this.query.sceneId !== null && this.query.sceneId !== undefined && this.query.sceneId !== '') {
          params.sceneId = this.query.sceneId
        }
        if (this.query.dataType && this.query.dataType.trim()) {
          params.dataType = this.query.dataType.trim()
        }
        if (this.query.keyword && this.query.keyword.trim()) {
          params.keyword = this.query.keyword.trim()
        }

        console.log('查询参数:', params)
        const r = await analysisApi.list(params)
        console.log('返回结果:', r.data)
        this.list = r.data?.list || []
        this.total = r.data?.total || 0
      } catch (e) {
        console.error('加载分析结果失败', e)
        this.$message.error('加载数据失败')
      } finally {
        this.loading = false
      }
    },
    async loadStats() { const r = await analysisApi.statistics(); this.statsByType = r.data || [] },
    statusType(s) { return { COMPLETED: 'success', PENDING: 'info', RUNNING: 'warning', FAILED: 'danger' }[s] || 'info' },
    viewResult(row) { this.resultRow = row;this.resultVisible = true},
    prettyJson(str) { try { return JSON.stringify(JSON.parse(str), null, 2) } catch { return str } },
    async handleCreate() {
      if (!this.createForm.dataId || !this.createForm.dataType) return this.$message.warning('请填写必填项')
      
      console.log('创建表单数据:', this.createForm)
      
      this.saving = true
      try {
        this.createForm.confidence = this.confidenceSlider / 100
        await analysisApi.create(this.createForm)
        this.$message.success('保存成功')
        this.createVisible = false
        // 重置表单
        this.createForm = { dataType: 'OPTICAL', dataId: null, sceneId: null, resultType: 'TARGET_DETECT', modelName: '', modelVersion: '', resultData: '' }
        this.confidenceSlider = 95
        // 刷新列表和统计
        this.loadData()
        this.loadStats()
      } catch (e) {
        console.error('创建失败', e)
        console.error('错误响应:', e.response)
        console.error('错误状态:', e.response?.status)
        console.error('错误数据:', e.response?.data)
        this.$message.error('创建失败：' + (e.response?.data?.message || e.message || '未知错误'))
      } finally { 
        this.saving = false 
      }
    },
    handleDelete(row) {
      this.$confirm('确定删除该分析结果？', '警告', { type: 'warning' })
        .then(async () => { await analysisApi.delete(row.id); this.$message.success('删除成功'); this.loadData() })
        .catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.result-json {
  background: $bg-base;
  border: 1px solid $border-color;
  border-radius: $radius-md;
  padding: 16px;
  font-family: $font-mono;
  font-size: 12px;
  color: $success;
  overflow: auto;
  max-height: 360px;
  white-space: pre-wrap;
}
</style>
