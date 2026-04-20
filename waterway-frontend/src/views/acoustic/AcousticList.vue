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
        <el-select v-model="query.dataSubType" placeholder="声学类型" clearable style="width:130px" @change="loadData">
          <el-option label="主动声纳" value="SONAR" />
          <el-option label="水听器" value="HYDROPHONE" />
          <el-option label="被动声学" value="PASSIVE" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索文件名/标签"
                  prefix-icon="el-icon-search" clearable style="width:200px" @change="loadData" />
      </template>
      <template #actions>
        <el-button v-if="selected.length" type="success" icon="el-icon-download"
                   :loading="downloading" @click="handleDownload">
          下载选中({{ selected.length }})
        </el-button>
        <el-button type="primary" icon="el-icon-upload2" @click="openUploadDialog">上传声学数据</el-button>
      </template>

      <el-table-column label="声谱图" width="70">
        <template slot-scope="{row}">
          <div style="display:flex;align-items:center;justify-content:center">
            <img v-if="row.spectrogramPath"
                 :src="getPreviewUrl(row.spectrogramPath)"
                 style="width:40px;height:40px;object-fit:cover;border-radius:4px;border:1px solid #1E3A5F"
                 @click="detailRow = row; detailVisible = true" />
            <i v-else class="el-icon-headset" style="font-size:24px;color:#4A6080"
               @click="detailRow = row; detailVisible = true"></i>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="fileName" label="文件名" min-width="200" show-overflow-tooltip>
        <template slot-scope="{row}">
          <span style="color:#4C97FF;cursor:pointer" @click="detailRow = row; detailVisible = true">{{ row.fileName }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="sceneName" label="所属场景" width="140" />
      <el-table-column prop="acousticType" label="声学类型" width="110">
        <template slot-scope="{row}">
          <span class="tag-acoustic">{{ acousticTypeMap[row.acousticType] || row.acousticType || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="频率范围" width="130">
        <template slot-scope="{row}">
          <span style="font-family:var(--font-mono);font-size:11px;color:#8BA0C4">{{ row.frequencyRange || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="采样率(Hz)" width="110">
        <template slot-scope="{row}">
          <span style="font-family:var(--font-mono);font-size:12px">{{ row.sampleRate || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="水深(m)" width="90">
        <template slot-scope="{row}">{{ row.depth || '-' }}</template>
      </el-table-column>
      <el-table-column prop="fileSize" label="文件大小" width="100">
        <template slot-scope="{row}">{{ formatFileSize(row.fileSize) }}</template>
      </el-table-column>
      <el-table-column prop="captureTime" label="采集时间" width="150">
        <template slot-scope="{row}">{{ formatDate(row.captureTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template slot-scope="{row}" >
          <el-button type="text" size="mini" @click="detailRow = row; detailVisible = true">查看</el-button>
          <el-button v-if="isAudioFile(row.fileType)" type="text" size="mini"
                     style="color:#00C896" @click="openAudioPlayer(row)">播放</el-button>
          <el-button type="text" size="mini" @click="openEdit(row)">编辑</el-button>
          <el-button type="text" size="mini" style="color:#FF4757" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </DataTable>

    <!-- 上传弹窗 -->
    <el-dialog title="上传声学数据" :visible.sync="uploadVisible" width="540px" @close="resetUploadForm">
      <el-form :model="uploadForm" ref="uploadForm" label-width="90px">
        <el-form-item label="所属场景" required>
          <el-select v-model="uploadForm.sceneId" placeholder="请选择场景" style="width:100%">
            <el-option v-for="s in scenes" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="声学类型">
          <el-select v-model="uploadForm.acousticType" style="width:100%">
            <el-option label="主动声纳 (SONAR)" value="SONAR" />
            <el-option label="水听器 (HYDROPHONE)" value="HYDROPHONE" />
            <el-option label="被动声学 (PASSIVE)" value="PASSIVE" />
          </el-select>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="频率范围">
              <el-input v-model="uploadForm.frequencyRange" placeholder="如：20Hz-20kHz" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="采样率(Hz)">
              <el-input v-model.number="uploadForm.sampleRate" placeholder="如：44100" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="水深(m)">
          <el-input v-model.number="uploadForm.depth" placeholder="如：10.5" />
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="uploadForm.tags" placeholder="多个标签逗号分隔" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="uploadForm.description" :rows="2" />
        </el-form-item>
        <el-form-item label="文件选择" required>
          <el-upload ref="acousticUploader" action="#" :auto-upload="false" :limit="10" multiple
                     accept=".wav,.mp3,.bmp,.png,.dat,.flac,.ogg"
                     :file-list="uploadFiles"
                     :on-change="onFileChange"
                     :on-remove="onFileRemove">
            <el-button icon="el-icon-folder-opened">选择文件</el-button>
            <div slot="tip" style="font-size:12px;color:#4A6080">支持 WAV/MP3/FLAC/BMP/DAT 等格式</div>
          </el-upload>
        </el-form-item>
        <el-progress v-if="uploadProgress > 0" :percentage="uploadProgress" :stroke-width="6" style="margin-top:8px" />
      </el-form>
      <div slot="footer">
        <el-button @click="uploadVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="handleUpload">开始上传</el-button>
      </div>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog :title="detailRow && detailRow.fileName" :visible.sync="detailVisible"
               width="800px" @close="detailVisible = false; detailRow = null">
      <div v-if="detailRow" class="detail-container">
        <!-- 左侧：播放器和声谱图 -->
        <div class="media-section">
          <!-- 音频播放器 -->
          <div v-if="isAudioFile(detailRow.fileType)" class="player-card">
            <div class="card-header">
              <i class="el-icon-headset"></i>
              <span class="card-title">音频播放</span>
            </div>
            <div class="card-content">
              <audio controls :src="getPreviewUrl(detailRow.filePath)"
                     class="audio-player" preload="metadata">
                您的浏览器不支持音频播放
              </audio>
            </div>
          </div>
          
          <!-- 声谱图 -->
          <div v-if="detailRow.spectrogramPath" class="spectrogram-card">
            <div class="card-header">
              <i class="el-icon-picture-outline"></i>
              <span class="card-title">声谱图</span>
            </div>
            <div class="card-content">
              <img :src="getPreviewUrl(detailRow.spectrogramPath)"
                   class="spectrogram-image" />
            </div>
          </div>
        </div>

        <!-- 右侧：详细信息 -->
        <div class="info-section">
          <div class="info-header">
            <i class="el-icon-document"></i>
            <span class="info-title">详细信息</span>
          </div>
          <div class="detail-grid">
            <div class="detail-item" v-for="item in detailFields" :key="item.key">
              <div class="detail-label">
                <i :class="getItemIcon(item.key)"></i>
                {{ item.label }}
              </div>
              <div class="detail-value" :class="getValueClass(item.key, item.filter)">
                {{ formatDetailValue(detailRow[item.key], item.filter) }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 音频播放弹窗（独立小窗，方便边播放边操作） -->
    <el-dialog :title="'播放: ' + (audioRow && audioRow.fileName || '')"
               :visible.sync="audioVisible" width="450px"
               @close="audioVisible = false; audioRow = null">
      <div v-if="audioRow" style="text-align:center">
        <div style="margin-bottom:16px">
          <i class="el-icon-headset" style="font-size:48px;color:#00C896"></i>
        </div>
        <audio ref="audioPlayer" controls autoplay
               :src="getPreviewUrl(audioRow.filePath)"
               style="width:100%" preload="auto">
          您的浏览器不支持音频播放
        </audio>
        <div class="audio-info">
          <span>类型: {{ acousticTypeMap[audioRow.acousticType] || '-' }}</span>
          <span>采样率: {{ audioRow.sampleRate || '-' }} Hz</span>
          <span>大小: {{ formatFileSize(audioRow.fileSize) }}</span>
        </div>
      </div>
    </el-dialog>

    <!-- 编辑弹窗 -->
    <el-dialog title="编辑声学数据" :visible.sync="editVisible" width="540px" @close="editFile = null; editFilePreview = ''">
      <el-form :model="editForm" ref="editForm" label-width="100px">
        <el-form-item label="当前文件">
          <div class="edit-file-preview">
            <audio v-if="isAudioFile(editForm.fileType)" controls :src="getPreviewUrl(editForm.filePath)" class="edit-current-audio" />
            <div v-else-if="editForm.filePath" class="edit-current-file">
              <i class="el-icon-document"></i>
              <span>{{ editForm.fileName }}</span>
            </div>
            <i v-else class="el-icon-headset edit-no-file"></i>
          </div>
        </el-form-item>
        <el-form-item label="替换文件">
          <el-upload
            class="edit-uploader"
            action="#"
            :auto-upload="false"
            :show-file-list="false"
            :before-upload="beforeEditUpload"
            :on-change="handleEditFileChange"
            accept=".wav,.mp3,.flac,.ogg,.dat,.bmp,.png">
            <div v-if="editFilePreview" class="edit-upload-preview">
              <i class="el-icon-document"></i>
              <span>{{ editFile.name }}</span>
            </div>
            <div v-else class="edit-upload-placeholder">
              <i class="el-icon-upload2"></i>
              <span>点击替换文件</span>
            </div>
          </el-upload>
          <div v-if="editFile" class="edit-file-tip">已选择: {{ editFile.name }}</div>
        </el-form-item>
        
        <el-form-item label="所属场景">
          <el-select v-model="editForm.sceneId" style="width:100%" placeholder="请选择场景">
            <el-option v-for="scene in scenes" :key="scene.id" :label="scene.name" :value="scene.id" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="声学类型">
          <el-select v-model="editForm.acousticType" style="width:100%">
            <el-option label="主动声纳" value="SONAR" />
            <el-option label="水听器" value="HYDROPHONE" />
            <el-option label="被动声学" value="PASSIVE" />
          </el-select>
        </el-form-item>
        
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="频率范围">
              <el-input v-model="editForm.frequencyRange" placeholder="如：20Hz-20kHz" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="采样率 (Hz)">
              <el-input-number v-model.number="editForm.sampleRate" :min="1" :max="10000000" placeholder="如：44100" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="水深 (m)">
          <el-input-number v-model.number="editForm.depth" :min="0" :precision="2" :step="0.1" placeholder="如：10.5" style="width:100%" />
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
        <el-button type="primary" :loading="editSaving" @click="saveEdit">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { acousticApi, sceneApi } from '@/api'
import DataTable from '@/components/DataTable.vue'
import dayjs from 'dayjs'

export default {
  name: 'AcousticList',
  components: { DataTable },
  data() {
    return {
      list: [], loading: false, total: 0, selected: [], scenes: [],
      query: { sceneId: null, dataSubType: '', keyword: '', pageNum: 1, pageSize: 10 },
      uploadVisible: false, uploading: false, uploadProgress: 0, uploadFiles: [],
      uploadForm: { sceneId: null, acousticType: 'SONAR', frequencyRange: '', sampleRate: null, depth: null, tags: '', description: '' },
      detailRow: null,
      detailVisible: false,
      audioRow: null,
      audioVisible: false,
      editVisible: false,
      editForm: {},
      editSaving: false,
      editFile: null,
      editFilePreview: '',
      downloading: false,
      acousticTypeMap: { 'SONAR': '主动声纳', 'HYDROPHONE': '水听器', 'PASSIVE': '被动声学' },
      detailFields: [
        { key: 'sceneName', label: '所属场景' },
        { key: 'acousticType', label: '声学类型' },
        { key: 'fileType', label: '文件格式' },
        { key: 'fileSize', label: '文件大小', filter: 'size' },
        { key: 'frequencyRange', label: '频率范围' },
        { key: 'sampleRate', label: '采样率(Hz)' },
        { key: 'duration', label: '时长(s)' },
        { key: 'depth', label: '水深(m)' },
        { key: 'waterTemp', label: '水温(℃)' },
        { key: 'captureDevice', label: '采集设备' },
        { key: 'tags', label: '标签' },
        { key: 'uploaderName', label: '上传人' }
      ]
    }
  },
  mounted() { this.loadScenes(); this.loadData() },
  methods: {
    // ========== 工具方法 ==========
    getItemIcon(key) {
      const iconMap = {
        'sceneName': 'el-icon-location-outline',
        'acousticType': 'el-icon-coordinate',
        'fileType': 'el-icon-files',
        'fileSize': 'el-icon-coin',
        'frequencyRange': 'el-icon-waveform',
        'sampleRate': 'el-icon-monitor',
        'duration': 'el-icon-time',
        'depth': 'el-icon-ship',
        'waterTemp': 'el-icon-sunny',
        'captureDevice': 'el-icon-headset',
        'tags': 'el-icon-price-tags',
        'uploaderName': 'el-icon-user'
      }
      return iconMap[key] || 'el-icon-info'
    },
    getValueClass(key, filter) {
      const classes = []
      if (['fileSize', 'frequencyRange', 'sampleRate', 'duration', 'depth', 'waterTemp'].includes(key)) {
        classes.push('mono')
      }
      if (key === 'sceneName') {
        classes.push('highlight')
      }
      return classes.join(' ')
    },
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
    formatDetailValue(val, filter) {
      if (!val && val !== 0) return '-'
      if (filter === 'size') return this.formatFileSize(val)
      if (filter === 'date') return this.formatDate(val)
      return val
    },
    getPreviewUrl(path) {
      if (!path) return ''
      return '/api/file/preview?path=' + encodeURIComponent(path)
    },
    isAudioFile(fileType) {
      if (!fileType) return false
      const t = fileType.toUpperCase()
      return ['WAV', 'MP3', 'FLAC', 'OGG', 'AAC', 'WMA', 'M4A'].includes(t)
    },

    // ========== 分页 ==========
    onPageChange(p) { this.query.pageNum = p; this.loadData() },
    onSizeChange(s) { this.query.pageSize = s; this.query.pageNum = 1; this.loadData() },

    // ========== 加载数据 ==========
    async loadScenes() {
      try { const r = await sceneApi.list(); this.scenes = r.data || [] }
      catch (e) { console.warn('加载场景失败', e) }
    },
    async loadData() {
      this.loading = true
      try {
        const r = await acousticApi.list(this.query)
        this.list = r.data?.list || []
        this.total = r.data?.total || 0
      } catch (e) {
        console.error('加载声学数据失败', e)
      } finally { this.loading = false }
    },

    // ========== 上传 ==========
    onFileChange(file, fileList) { this.uploadFiles = fileList },
    onFileRemove(file, fileList) { this.uploadFiles = fileList },
    openUploadDialog() {
      this.uploadForm = { sceneId: null, acousticType: 'SONAR', frequencyRange: '', sampleRate: null, depth: null, tags: '', description: '' }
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
          const rawFile = fileItem.raw || fileItem
          if (!rawFile) continue

          const fd = new FormData()
          fd.append('file', rawFile)
          fd.append('sceneId', this.uploadForm.sceneId)
          fd.append('acousticType', this.uploadForm.acousticType || 'SONAR')
          if (this.uploadForm.frequencyRange) fd.append('frequencyRange', this.uploadForm.frequencyRange)
          if (this.uploadForm.sampleRate) fd.append('sampleRate', this.uploadForm.sampleRate)
          if (this.uploadForm.depth != null && this.uploadForm.depth !== '') fd.append('depth', this.uploadForm.depth)
          if (this.uploadForm.tags) fd.append('tags', this.uploadForm.tags)
          if (this.uploadForm.description) fd.append('description', this.uploadForm.description)

          await acousticApi.upload(fd, e => {
            this.uploadProgress = Math.round(((i + (e.loaded / e.total)) / this.uploadFiles.length) * 100)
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
        // ★ 修复：blob 响应返回完整 response
        const response = await acousticApi.download(ids)
        const blob = new Blob([response.data], { type: 'application/zip' })
        const url = URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = `acoustic_data_${Date.now()}.zip`
        document.body.appendChild(a)
        a.click()
        document.body.removeChild(a)
        URL.revokeObjectURL(url)
        this.$message.success('下载成功')
      } catch (e) {
        this.$message.error('下载失败：' + (e.message || '未知错误'))
      } finally { this.downloading = false }
    },

    // ========== 音频播放 ==========
    openAudioPlayer(row) {
      this.audioRow = row
      this.audioVisible = true
    },

    // ========== 编辑 ==========
    openEdit(row) {
      this.editForm = { ...row }
      this.editFile = null
      this.editFilePreview = ''
      this.editVisible = true
    },
    beforeEditUpload(file) {
      const validTypes = ['.wav', '.mp3', '.flac', '.ogg', '.dat', '.bmp', '.png', '.jpg', '.jpeg']
      const ext = '.' + file.name.split('.').pop().toLowerCase()
      if (!validTypes.includes(ext)) {
        this.$message.error('只能上传 WAV/MP3/FLAC/OGG/DAT/BMP/PNG 格式的文件!')
        return false
      }
      const isLt500M = file.size / 1024 / 1024 < 500
      if (!isLt500M) {
        this.$message.error('文件大小不能超过 500MB!')
        return false
      }
      return false // 阻止自动上传
    },
    handleEditFileChange(file) {
      this.editFile = file.raw || file
      this.editFilePreview = true
    },
    async saveEdit() {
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
          // 跳过 id、createTime、updateTime、uploaderName、sceneName、filePath、fileName、fileSize、fileType、spectrogramPath、uploadBy
          if (['id', 'createTime', 'updateTime', 'uploaderName', 'sceneName', 'filePath', 'fileName', 'fileSize', 'fileType', 'spectrogramPath', 'uploadBy'].includes(key)) {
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
        await acousticApi.update(this.editForm.id, formData)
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
      this.$confirm(`确定删除「${row.fileName}」？`, '警告', { type: 'warning' })
          .then(async () => {
            await acousticApi.delete(row.id)
            this.$message.success('删除成功')
            this.loadData()
          }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
// ========== 详情页样式优化 ==========
.detail-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  max-height: 70vh;
}

// 媒体区域（播放器 + 声谱图）
.media-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.player-card,
.spectrogram-card {
  background: $bg-card;
  border-radius: $radius-md;
  overflow: hidden;
  border: 1px solid $border-color;
  transition: all 0.3s ease;
  
  &:hover {
    border-color: rgba($primary, 0.3);
    box-shadow: 0 4px 12px rgba($primary, 0.1);
  }
  
  .card-header {
    background: linear-gradient(135deg, rgba($primary, 0.15), rgba($primary, 0.05));
    padding: 12px 16px;
    border-bottom: 1px solid rgba($primary, 0.2);
    display: flex;
    align-items: center;
    gap: 8px;
    
    i {
      font-size: 16px;
      color: $primary;
    }
    
    .card-title {
      font-size: 14px;
      font-weight: 600;
      color: $text-primary;
      font-family: var(--font-display);
    }
  }
  
  .card-content {
    padding: 16px;
    background: #0a0e1a;
  }
}

.audio-player {
  width: 100%;
  border-radius: 6px;
}

.spectrogram-image {
  max-width: 100%;
  max-height: 200px;
  border-radius: 6px;
  object-fit: contain;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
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
  grid-template-columns: 1fr;
  gap: 12px;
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
}

// 保留旧的音频和声谱图区域样式（兼容）
.audio-player-section {
  background: rgba(0,200,150,0.06);
  border: 1px solid rgba(0,200,150,0.2);
  border-radius: 8px;
  padding: 14px 16px;
  margin-bottom: 12px;
}
.spectrogram-section {
  background: rgba(76,151,255,0.06);
  border: 1px solid rgba(76,151,255,0.2);
  border-radius: 8px;
  padding: 14px 16px;
  margin-bottom: 12px;
}
.audio-player-label {
  font-size: 12px;
  color: $text-muted;
  margin-bottom: 8px;
  font-family: var(--font-mono);
}
.audio-info {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 12px;
  font-size: 12px;
  color: $text-muted;
}

// ========== 编辑弹窗文件上传样式 ==========
.edit-file-preview {
  width: 100%;
  min-height: 80px;
  background: #0a0e1a;
  border-radius: $radius-md;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid $border-color;
  overflow: hidden;
  
  .edit-current-audio {
    width: 100%;
    max-width: 100%;
    height: 40px;
  }
  
  .edit-current-file {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 20px;
    background: rgba($primary, 0.1);
    border-radius: $radius-md;
    
    i {
      font-size: 24px;
      color: $primary;
    }
    
    span {
      font-size: 13px;
      color: $text-primary;
    }
  }
  
  .edit-no-file {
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
  height: 80px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  background: rgba($success, 0.1);
  border: 2px dashed $success;
  border-radius: $radius-md;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    border-color: #00ffaa;
    box-shadow: 0 0 12px rgba($success, 0.3);
  }
  
  i {
    font-size: 24px;
    color: $success;
  }
  
  span {
    font-size: 11px;
    color: $text-primary;
    word-break: break-all;
    text-align: center;
  }
}

.edit-upload-placeholder {
  width: 120px;
  height: 80px;
  border: 2px dashed $border-color;
  border-radius: $radius-md;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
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
    font-size: 28px;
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