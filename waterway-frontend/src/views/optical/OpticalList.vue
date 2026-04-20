<template>
  <div>
    <DataTable :data="list" :loading="loading" :total="total"
               :page="query.pageNum" :page-size="query.pageSize"
               selectable @selection-change="selected = $event"
               @page-change="onPageChange"
               @size-change="onSizeChange">
      <template #filter>
        <el-select v-model="query.sceneId" placeholder="选择场景" clearable style="width:150px" @change="loadData">
          <el-option v-for="s in scenes" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
        <el-select v-model="query.dataSubType" placeholder="图像类型" clearable style="width:130px" @change="loadData">
          <el-option label="可见光" value="VISIBLE" />
          <el-option label="红外" value="INFRARED" />
          <el-option label="夜视" value="NIGHT" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索文件名/标签"
                  prefix-icon="el-icon-search" clearable style="width:200px" @change="loadData" />
        <el-date-picker v-model="dateRange" type="datetimerange"
                        range-separator="至" start-placeholder="采集开始" end-placeholder="采集结束"
                        style="width:340px" @change="onDateChange" />
      </template>
      <template #actions>
        <el-button v-if="selected.length" type="success" icon="el-icon-download"
                   :loading="downloading"
                   @click="handleDownload">下载选中({{ selected.length }})</el-button>
        <el-button type="primary" icon="el-icon-upload2" @click="openUploadDialog">上传光学数据</el-button>
      </template>

      <el-table-column label="预览" width="70">
        <template slot-scope="{row}">
          <div class="thumb-cell">
            <img v-if="row.thumbnailPath" :src="getPreviewUrl(row.thumbnailPath)"
                 class="thumb-img" @click="previewRow = row; previewVisible = true" />
            <img v-else-if="isImageFile(row.fileType)" :src="getPreviewUrl(row.filePath)"
                 class="thumb-img" @click="previewRow = row; previewVisible = true" />
            <i v-else class="el-icon-picture-outline thumb-placeholder"></i>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="fileName" label="文件名" min-width="200" show-overflow-tooltip>
        <template slot-scope="{row}">
          <span class="file-name" @click="previewRow = row; previewVisible = true">{{ row.fileName }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="sceneName" label="所属场景" width="150" />
      <el-table-column prop="imageType" label="图像类型" width="100">
        <template slot-scope="{row}">
          <span class="tag-optical">{{ imageTypeMap[row.imageType] || row.imageType || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="分辨率" width="110">
        <template slot-scope="{row}">
          <span style="font-family:var(--font-mono);font-size:12px;color:#8BA0C4">
            {{ row.width && row.height ? `${row.width}×${row.height}` : '-' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="fileSize" label="文件大小" width="100">
        <template slot-scope="{row}">{{ formatFileSize(row.fileSize) }}</template>
      </el-table-column>
      <el-table-column prop="weather" label="天气" width="80" />
      <el-table-column prop="captureTime" label="采集时间" width="150">
        <template slot-scope="{row}">{{ formatDate(row.captureTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="130" fixed="right">
        <template slot-scope="{row}">
          <el-button type="text" size="mini" @click="previewRow = row; previewVisible = true">查看</el-button>
          <el-button type="text" size="mini" @click="openEditDialog(row)">编辑</el-button>
          <el-button type="text" size="mini" style="color:#FF4757" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </DataTable>

    <!-- 上传弹窗 -->
    <el-dialog title="上传光学数据" :visible.sync="uploadVisible" width="540px" @close="resetUploadForm">
      <el-form :model="uploadForm" ref="uploadForm" label-width="90px">
        <el-form-item label="所属场景" required>
          <el-select v-model="uploadForm.sceneId" placeholder="请选择场景" style="width:100%">
            <el-option v-for="s in scenes" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="图像类型">
          <el-select v-model="uploadForm.imageType" style="width:100%">
            <el-option label="可见光 (VISIBLE)" value="VISIBLE" />
            <el-option label="红外 (INFRARED)" value="INFRARED" />
            <el-option label="夜视 (NIGHT)" value="NIGHT" />
          </el-select>
        </el-form-item>
        <el-form-item label="采集设备">
          <el-input v-model="uploadForm.captureDevice" placeholder="如：DJI Phantom 4" />
        </el-form-item>
        <el-form-item label="天气条件">
          <el-select v-model="uploadForm.weather" style="width:100%" clearable>
            <el-option label="晴" value="晴" /><el-option label="多云" value="多云" />
            <el-option label="阴" value="阴" /><el-option label="雨" value="雨" />
            <el-option label="雾" value="雾" />
          </el-select>
        </el-form-item>
        <el-form-item label="分辨率">
          <el-input v-model="uploadForm.resolution" placeholder="如：1920x1080" />
        </el-form-item>
        <el-form-item label="采集时间">
          <el-date-picker v-model="uploadForm.captureTime" type="datetime" placeholder="选择采集时间"
                          style="width:100%" format="yyyy-MM-dd HH:mm:ss" value-format="yyyy-MM-ddTHH:mm:ss" />
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="uploadForm.tags" placeholder="多个标签用逗号分隔" />
        </el-form-item>

        <el-form-item label="描述">
          <el-input type="textarea" v-model="uploadForm.description" :rows="2" />
        </el-form-item>
        <el-form-item label="文件选择" required>
          <el-upload ref="uploader" action="#" :auto-upload="false" :limit="10" multiple
                     accept=".jpg,.jpeg,.png,.tiff,.bmp"
                     :file-list="uploadFiles"
                     :on-change="onFileChange"
                     :on-remove="onFileRemove">
            <el-button icon="el-icon-folder-opened">选择文件</el-button>
            <div slot="tip" style="font-size:12px;color:#4A6080">支持 JPG/PNG/TIFF/BMP，可多选</div>
          </el-upload>
        </el-form-item>
        <div v-if="uploadProgress > 0" style="margin-top:8px">
          <el-progress :percentage="uploadProgress" :stroke-width="6" />
        </div>
      </el-form>
      <div slot="footer">
        <el-button @click="uploadVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="handleUpload">开始上传</el-button>
      </div>
    </el-dialog>

    <!-- 详情/预览弹窗 -->
    <el-dialog :title="previewRow && previewRow.fileName" :visible.sync="previewVisible"
               width="750px" @close="previewVisible = false; previewRow = null">
      <div v-if="previewRow" class="detail-container">
        <!-- 预览区域 -->
        <div class="preview-section">
          <div class="preview-header">
            <i class="el-icon-picture-outline"></i>
            <span class="preview-title">图像预览</span>
          </div>
          <div class="preview-content">
            <img v-if="previewRow.filePath && isImageFile(previewRow.fileType)"
                 :src="getPreviewUrl(previewRow.filePath)"
                 class="preview-image" />
            <div v-else class="no-preview">
              <i class="el-icon-picture-outline-outline"></i>
              <p>暂无预览</p>
            </div>
          </div>
        </div>

        <!-- 信息区域 -->
        <div class="info-section">
          <div class="info-header">
            <i class="el-icon-document"></i>
            <span class="info-title">详细信息</span>
          </div>
          <div class="detail-grid">
            <div class="detail-item">
              <div class="detail-label"><i class="el-icon-location-outline"></i> 所属场景</div>
              <div class="detail-value highlight">{{ previewRow.sceneName || '-' }}</div>
            </div>
            <div class="detail-item">
              <div class="detail-label"><i class="el-icon-camera"></i> 图像类型</div>
              <div class="detail-value">
                <el-tag size="mini" effect="plain">{{ imageTypeMap[previewRow.imageType] || previewRow.imageType || '-' }}</el-tag>
              </div>
            </div>
            <div class="detail-item">
              <div class="detail-label"><i class="el-icon-files"></i> 文件格式</div>
              <div class="detail-value mono">{{ previewRow.fileType || '-' }}</div>
            </div>
            <div class="detail-item">
              <div class="detail-label"><i class="el-icon-coin"></i> 文件大小</div>
              <div class="detail-value mono">{{ formatFileSize(previewRow.fileSize) }}</div>
            </div>
            <div class="detail-item">
              <div class="detail-label"><i class="el-icon-crop"></i> 分辨率</div>
              <div class="detail-value mono">{{ previewRow.width && previewRow.height ? `${previewRow.width}×${previewRow.height}` : '-' }}</div>
            </div>
            <div class="detail-item">
              <div class="detail-label"><i class="el-icon-time"></i> 采集时间</div>
              <div class="detail-value mono">{{ formatDate(previewRow.captureTime) }}</div>
            </div>
            <div class="detail-item">
              <div class="detail-label"><i class="el-icon-coordinate"></i> 采集设备</div>
              <div class="detail-value">{{ previewRow.captureDevice || '-' }}</div>
            </div>
            <div class="detail-item">
              <div class="detail-label"><i class="el-icon-sunny"></i> 天气</div>
              <div class="detail-value">{{ previewRow.weather || '-' }}</div>
            </div>
            <div class="detail-item full-width">
              <div class="detail-label"><i class="el-icon-price-tags"></i> 标签</div>
              <div class="detail-value tags">{{ previewRow.tags || '-' }}</div>
            </div>
            <div class="detail-item full-width">
              <div class="detail-label"><i class="el-icon-user"></i> 上传人</div>
              <div class="detail-value">{{ previewRow.uploaderName || '-' }}</div>
            </div>
            <div class="detail-item full-width">
              <div class="detail-label"><i class="el-icon-notebook-2"></i> 描述</div>
              <div class="detail-value description">{{ previewRow.description || '-' }}</div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 编辑弹窗 -->
    <el-dialog title="编辑光学数据" :visible.sync="editVisible" width="540px" @close="editFile = null; editFilePreview = ''">
      <el-form :model="editForm" ref="editForm" label-width="100px">
        <el-form-item label="当前图像">
          <div class="edit-image-preview">
            <img v-if="editForm.filePath" :src="getPreviewUrl(editForm.filePath)" class="edit-current-img" />
            <i v-else class="el-icon-picture-outline edit-no-image"></i>
          </div>
        </el-form-item>
        <el-form-item label="替换图像">
          <el-upload
            class="edit-uploader"
            action="#"
            :auto-upload="false"
            :show-file-list="false"
            :before-upload="beforeEditUpload"
            :on-change="handleEditFileChange"
            accept=".jpg,.jpeg,.png,.tiff,.bmp">
            <img v-if="editFilePreview" :src="editFilePreview" class="edit-upload-preview" />
            <div v-else class="edit-upload-placeholder">
              <i class="el-icon-upload2"></i>
              <span>点击替换图片</span>
            </div>
          </el-upload>
          <div v-if="editFile" class="edit-file-tip">已选择: {{ editFile.name }}</div>
        </el-form-item>
        
        <el-form-item label="图像类型">
          <el-select v-model="editForm.imageType" style="width:100%">
            <el-option label="可见光" value="VISIBLE" />
            <el-option label="红外" value="INFRARED" />
            <el-option label="夜视" value="NIGHT" />
          </el-select>
        </el-form-item>
        
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="宽度">
              <el-input-number v-model.number="editForm.width" :min="1" :max="10000" placeholder="如：1920" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="高度">
              <el-input-number v-model.number="editForm.height" :min="1" :max="10000" placeholder="如：1080" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="采集时间">
          <el-date-picker
            v-model="editForm.captureTime"
            type="datetime"
            placeholder="选择采集时间"
            style="width:100%"
            format="yyyy-MM-dd HH:mm:ss"
            value-format="yyyy-MM-ddTHH:mm:ss" />
        </el-form-item>
        
        <el-form-item label="天气条件">
          <el-select v-model="editForm.weather" style="width:100%" clearable>
            <el-option label="晴" value="晴" />
            <el-option label="多云" value="多云" />
            <el-option label="阴" value="阴" />
            <el-option label="雨" value="雨" />
            <el-option label="雾" value="雾" />
          </el-select>
        </el-form-item>
        <el-form-item label="采集设备">
          <el-input v-model="editForm.captureDevice" />
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="editForm.tags" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="editForm.description" :rows="2" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="editSaving" @click="handleEditSave">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { opticalApi, sceneApi } from '@/api'
import DataTable from '@/components/DataTable.vue'
import dayjs from 'dayjs'

export default {
  name: 'OpticalList',
  components: { DataTable },
  data() {
    return {
      list: [], loading: false, total: 0, selected: [],
      scenes: [],
      query: { sceneId: null, dataSubType: '', keyword: '', pageNum: 1, pageSize: 10, startTime: null, endTime: null },
      dateRange: null,
      uploadVisible: false, uploading: false, uploadProgress: 0,
      uploadFiles: [],
      uploadForm: { sceneId: null, imageType: 'VISIBLE', captureDevice: '', weather: '', resolution: '', captureTime: '', tags: '', description: '' },
      previewRow: null,
      previewVisible: false,
      editVisible: false,
      editForm: {},
      editSaving: false,
      editFile: null,
      editFilePreview: '',
      downloading: false,
      imageTypeMap: { 'VISIBLE': '可见光', 'INFRARED': '红外', 'NIGHT': '夜视' }
    }
  },
  mounted() { this.loadScenes(); this.loadData() },
  methods: {
    // ========== 工具方法 ==========
    formatFileSize(bytes) {
      if (!bytes) return '-'
      const kb = bytes / 1024
      if (kb < 1024) return kb.toFixed(1) + ' KB'
      return (kb / 1024).toFixed(2) + ' MB'
    },
    formatDate(val) {
      if (!val) return '-'
      return dayjs(val).format('YYYY-MM-DD HH:mm:ss')
    },
    getPreviewUrl(path) {
      if (!path) return ''
      return '/api/file/preview?path=' + encodeURIComponent(path)
    },
    isImageFile(fileType) {
      if (!fileType) return false
      const t = fileType.toUpperCase()
      return ['JPG', 'JPEG', 'PNG', 'TIFF', 'BMP', 'GIF', 'WEBP'].includes(t)
    },

    // ========== 分页 ==========
    onPageChange(p) { this.query.pageNum = p; this.loadData() },
    onSizeChange(s) { this.query.pageSize = s; this.query.pageNum = 1; this.loadData() },

    // ========== 加载数据 ==========
    async loadScenes() {
      try {
        const res = await sceneApi.list()
        this.scenes = res.data || []
      } catch (e) { console.warn('加载场景失败', e) }
    },
    async loadData() {
      this.loading = true
      try {
        const res = await opticalApi.list(this.query)
        this.list = res.data?.list || []
        this.total = res.data?.total || 0
      } catch (e) {
        console.error('加载光学数据失败', e)
      } finally { this.loading = false }
    },
    onDateChange(val) {
      this.query.startTime = val ? dayjs(val[0]).format('YYYY-MM-DDTHH:mm:ss') : null
      this.query.endTime = val ? dayjs(val[1]).format('YYYY-MM-DDTHH:mm:ss') : null
      this.loadData()
    },

    // ========== 上传 ==========
    onFileChange(file, fileList) { this.uploadFiles = fileList },
    onFileRemove(file, fileList) { this.uploadFiles = fileList },
    openUploadDialog() {
      this.uploadForm = { sceneId: null, imageType: 'VISIBLE', captureDevice: '', weather: '', resolution: '', captureTime: '', tags: '', description: '' }
      this.uploadFiles = []
      this.uploadProgress = 0
      this.uploadVisible = true
    },
    resetUploadForm() {
      this.uploadFiles = []
      this.uploadProgress = 0
    },
    async handleUpload() {
      if (!this.uploadForm.sceneId) return this.$message.warning('请选择场景')
      if (!this.uploadFiles.length) return this.$message.warning('请选择文件')
      this.uploading = true
      this.uploadProgress = 0
      let successCount = 0
      try {
        for (let i = 0; i < this.uploadFiles.length; i++) {
          const fileItem = this.uploadFiles[i]
          // ★ 修复：确保拿到原始 File 对象
          const rawFile = fileItem.raw || fileItem
          if (!rawFile) {
            console.warn('文件对象无效', fileItem)
            continue
          }

          const fd = new FormData()
          fd.append('file', rawFile)
          fd.append('sceneId', this.uploadForm.sceneId)
          fd.append('imageType', this.uploadForm.imageType || 'VISIBLE')
          // ★ 修复：只有非空值才 append，避免后端收到空字符串
          if (this.uploadForm.captureDevice) fd.append('captureDevice', this.uploadForm.captureDevice)
          if (this.uploadForm.weather) fd.append('weather', this.uploadForm.weather)
          if (this.uploadForm.resolution) fd.append('resolution', this.uploadForm.resolution)
          if (this.uploadForm.captureTime) fd.append('captureTime', this.uploadForm.captureTime)
          if (this.uploadForm.tags) fd.append('tags', this.uploadForm.tags)
          if (this.uploadForm.description) fd.append('description', this.uploadForm.description)

          await opticalApi.upload(fd, e => {
            const pct = Math.round(((i + (e.loaded / e.total)) / this.uploadFiles.length) * 100)
            this.uploadProgress = pct
          })
          successCount++
        }
        this.$message.success(`成功上传 ${successCount} 个文件`)
        this.uploadVisible = false
        this.uploadFiles = []
        this.uploadProgress = 0
        this.loadData()
      } catch (e) {
        this.$message.error('上传失败：' + (e.message || '未知错误'))
      } finally { this.uploading = false }
    },

    // ========== 下载 ==========
    async handleDownload() {
      if (!this.selected.length) return
      this.downloading = true
      try {
        const ids = this.selected.map(r => r.id)
        // ★ 修复：blob 响应经过拦截器后返回的是完整 response，数据在 response.data
        const response = await opticalApi.download(ids)
        const blob = new Blob([response.data], { type: 'application/zip' })
        const url = URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = `optical_data_${Date.now()}.zip`
        document.body.appendChild(a)
        a.click()
        document.body.removeChild(a)
        URL.revokeObjectURL(url)
        this.$message.success('下载成功')
      } catch (e) {
        this.$message.error('下载失败：' + (e.message || '未知错误'))
      } finally { this.downloading = false }
    },

    // ========== 编辑 ==========
    openEditDialog(row) {
      console.log('原始行数据:', row)
      this.editForm = { ...row }
      this.editFile = null
      this.editFilePreview = ''
      console.log('编辑表单初始化后:', this.editForm)
      console.log('width:', this.editForm.width, 'height:', this.editForm.height)
      this.editVisible = true
    },
    beforeEditUpload(file) {
      const isImage = ['image/jpeg', 'image/png', 'image/bmp', 'image/tiff', 'image/gif'].includes(file.type)
      const isLt100M = file.size / 1024 / 1024 < 100
      if (!isImage) {
        this.$message.error('只能上传 JPG/PNG/TIFF/BMP/GIF 格式的图片!')
        return false
      }
      if (!isLt100M) {
        this.$message.error('图片大小不能超过 100MB!')
        return false
      }
      return false // 阻止自动上传
    },
    handleEditFileChange(file) {
      this.editFile = file.raw || file
      // 生成预览图
      if (file.raw || file) {
        const reader = new FileReader()
        reader.onload = (e) => {
          this.editFilePreview = e.target.result
        }
        reader.readAsDataURL(this.editFile)
      }
    },
    async handleEditSave() {
      try {
        this.editSaving = true
        
        // 使用 FormData 上传（支持文件）
        const formData = new FormData()
        
        // 如果有新文件，添加文件
        if (this.editFile) {
          formData.append('file', this.editFile)
        }
        
        // 添加需要更新的字段
        Object.keys(this.editForm).forEach(key => {
          // 跳过 id、createTime、updateTime、uploaderName、sceneName、thumbnailPath、filePath、fileName、fileSize、fileType、uploadBy
          if (['id', 'createTime', 'updateTime', 'uploaderName', 'sceneName', 'thumbnailPath', 'filePath', 'fileName', 'fileSize', 'fileType', 'uploadBy'].includes(key)) {
            return
          }
          const value = this.editForm[key]
          // 只有非空值才添加
          if (value !== null && value !== undefined && value !== '') {
            formData.append(key, value)
          }
        })
        
        console.log('编辑提交数据:', this.editForm)
        console.log('是否有文件:', !!this.editFile)
        
        // 调用更新接口（使用 FormData）
        await opticalApi.update(this.editForm.id, formData)
        this.$message.success('更新成功')
        
        this.editVisible = false
        this.editFile = null
        this.editFilePreview = ''
        this.loadData()
      } catch (e) {
        console.error('更新失败', e)
        this.$message.error('更新失败：' + (e.response?.data?.message || e.message || '未知错误'))
      } finally {
        this.editSaving = false
      }
    },

    // ========== 删除 ==========
    handleDelete(row) {
      this.$confirm(`确定删除「${row.fileName}」？此操作将同时删除文件。`, '警告', { type: 'warning' })
          .then(async () => {
            await opticalApi.delete(row.id)
            this.$message.success('删除成功')
            this.loadData()
          }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.thumb-cell { display: flex; align-items: center; justify-content: center; }
.thumb-img {
  width: 40px; height: 40px; object-fit: cover; border-radius: 4px;
  cursor: pointer; border: 1px solid $border-color;
  &:hover { border-color: $primary; }
}
.thumb-placeholder { font-size: 24px; color: $text-muted; }
.file-name {
  color: $primary-light; cursor: pointer;
  &:hover { text-decoration: underline; }
}

// ========== 详情页样式优化 ==========
.detail-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  max-height: 70vh;
}

// 预览区域
.preview-section {
  background: $bg-card;
  border-radius: $radius-md;
  overflow: hidden;
  border: 1px solid rgba($primary, 0.2);
  
  .preview-header {
    background: linear-gradient(135deg, rgba($primary, 0.1), rgba($primary, 0.05));
    padding: 12px 16px;
    border-bottom: 1px solid rgba($primary, 0.2);
    display: flex;
    align-items: center;
    gap: 8px;
    
    i {
      font-size: 16px;
      color: $primary;
    }
    
    .preview-title {
      font-size: 14px;
      font-weight: 600;
      color: $text-primary;
      font-family: var(--font-display);
    }
  }
  
  .preview-content {
    padding: 16px;
    background: #0a0e1a;
    min-height: 300px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .preview-image {
      max-width: 100%;
      max-height: 400px;
      border-radius: 6px;
      object-fit: contain;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
    }
    
    .no-preview {
      text-align: center;
      color: $text-muted;
      
      i {
        font-size: 64px;
        margin-bottom: 12px;
        opacity: 0.3;
      }
      
      p {
        margin: 0;
        font-size: 13px;
      }
    }
  }
}

// 信息区域
.info-section {
  background: $bg-card;
  border-radius: $radius-md;
  overflow: hidden;
  border: 1px solid $border-color;
  
  .info-header {
    background: linear-gradient(135deg, rgba($success, 0.1), rgba($success, 0.05));
    padding: 12px 16px;
    border-bottom: 1px solid rgba($success, 0.2);
    display: flex;
    align-items: center;
    gap: 8px;
    
    i {
      font-size: 16px;
      color: $success;
    }
    
    .info-title {
      font-size: 14px;
      font-weight: 600;
      color: $text-primary;
      font-family: var(--font-display);
    }
  }
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px 16px;
  padding: 16px;
  max-height: calc(70vh - 60px);
  overflow-y: auto;
  
  // 自定义滚动条
  &::-webkit-scrollbar {
    width: 6px;
  }
  
  &::-webkit-scrollbar-track {
    background: rgba($border-color, 0.3);
    border-radius: 3px;
  }
  
  &::-webkit-scrollbar-thumb {
    background: rgba($primary, 0.5);
    border-radius: 3px;
    
    &:hover {
      background: rgba($primary, 0.7);
    }
  }
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 10px 12px;
  background: rgba($bg-base, 0.5);
  border-radius: 6px;
  transition: all 0.2s ease;
  
  &:hover {
    background: rgba($primary, 0.05);
    transform: translateY(-1px);
  }
  
  &.full-width {
    grid-column: 1 / -1;
  }
}

.detail-label {
  font-size: 11px;
  color: $text-muted;
  font-family: var(--font-mono);
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
  letter-spacing: 0.3px;
  
  i {
    font-size: 12px;
    color: $primary;
  }
}

.detail-value {
  font-size: 13px;
  color: $text-primary;
  word-break: break-all;
  line-height: 1.5;
  
  &.mono {
    font-family: var(--font-mono);
    font-size: 12px;
  }
  
  &.highlight {
    color: $primary-light;
    font-weight: 500;
  }
  
  &.tags {
    display: inline-block;
    max-width: 400px;
  }
  
  &.description {
    line-height: 1.6;
    color: $text-secondary;
  }
}

// ========== 编辑弹窗图片上传样式 ==========
.edit-image-preview {
  width: 100%;
  height: 160px;
  background: #0a0e1a;
  border-radius: $radius-md;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid $border-color;
  overflow: hidden;
  
  .edit-current-img {
    max-width: 100%;
    max-height: 100%;
    object-fit: contain;
    border-radius: 4px;
  }
  
  .edit-no-image {
    font-size: 48px;
    color: $text-muted;
    opacity: 0.3;
  }
}

.edit-uploader {
  display: inline-block;
  
  ::v-deep .el-upload {
    display: block;
  }
}

.edit-upload-preview {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: $radius-md;
  border: 2px dashed $primary;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    border-color: $primary-light;
    box-shadow: 0 0 12px rgba($primary, 0.3);
  }
}

.edit-upload-placeholder {
  width: 120px;
  height: 120px;
  border: 2px dashed $border-color;
  border-radius: $radius-md;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: rgba($bg-base, 0.5);
  
  &:hover {
    border-color: $primary;
    background: rgba($primary, 0.05);
    
    i {
      color: $primary-light;
    }
  }
  
  i {
    font-size: 32px;
    color: $text-muted;
    transition: color 0.3s ease;
  }
  
  span {
    font-size: 12px;
    color: $text-muted;
  }
}

.edit-file-tip {
  margin-top: 8px;
  font-size: 12px;
  color: $success;
  font-family: var(--font-mono);
}
</style>