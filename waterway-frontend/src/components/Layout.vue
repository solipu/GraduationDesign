<template>
  <!-- 布局容器：包含侧边栏和主内容区 -->
  <div class="layout" :class="{ 'sidebar-collapsed': collapsed }">
    <!-- 侧边栏区域 -->
    <aside class="sidebar">
      <!-- 侧边栏 Logo 区域：点击跳转到仪表盘 -->
      <div class="sidebar-logo" @click="$router.push('/dashboard')">
        <!-- Logo 图标 -->
        <div class="logo-icon"><i class="el-icon-ship"></i></div>
        <!-- Logo 文字：侧边栏展开时显示 -->
        <div class="logo-text" v-show="!collapsed">
          <div class="logo-title">IWMS</div>
          <div class="logo-sub">内河航道数据管理</div>
        </div>
      </div>

      <!-- 侧边栏导航菜单 -->
      <nav class="sidebar-nav">
        <!-- 遍历菜单项生成导航链接 -->
        <router-link v-for="item in menuItems" :key="item.path"
          :to="item.path" class="nav-item"
          :class="{ active: $route.path.startsWith(item.path) }">
          <!-- 菜单图标 -->
          <i :class="item.icon" class="nav-icon"></i>
          <!-- 菜单标签：侧边栏展开时显示 -->
          <span class="nav-label" v-show="!collapsed">{{ item.title }}</span>
          <!-- 徽章提示：有 badge 值且展开时显示 -->
          <span class="nav-badge" v-if="item.badge && !collapsed">{{ item.badge }}</span>
        </router-link>
      </nav>

      <!-- 侧边栏底部：用户信息和折叠按钮 -->
      <div class="sidebar-footer">
        <!-- 用户信息卡片：展开时显示 -->
        <div class="user-info" v-show="!collapsed">
          <!-- 用户头像：优先显示上传的头像，否则显示用户名首字母 -->
          <img v-if="userInfo && userInfo.avatar" :src="getAvatarUrl(userInfo.avatar)" class="user-avatar-img" />
          <div v-else class="user-avatar">{{ userInfo && userInfo.username ? userInfo.username[0].toUpperCase() : 'U' }}</div>
          <!-- 用户详情 -->
          <div class="user-detail">
            <div class="user-name">{{ userInfo && userInfo.username }}</div>
            <div class="user-role">{{ userInfo && userInfo.role === 'ADMIN' ? '管理员' : '普通用户' }}</div>
          </div>
        </div>
        <!-- 侧边栏折叠按钮 -->
        <el-tooltip :content="collapsed ? '展开' : '收起'" placement="right">
          <button class="collapse-btn" @click="toggleSidebar">
            <i :class="collapsed ? 'el-icon-d-arrow-right' : 'el-icon-d-arrow-left'"></i>
          </button>
        </el-tooltip>
      </div>
    </aside>

    <!-- 主内容包装器 -->
    <div class="main-wrapper">
      <!-- 顶部导航栏 -->
      <header class="header">
        <!-- 左侧：页面标题和系统状态 -->
        <div class="header-left">
          <!-- 页面标题 -->
          <div class="breadcrumb-title">{{ $route.meta.title || '数据总览' }}</div>
          <!-- 系统在线状态指示 -->
          <div class="header-signal">
            <span class="signal-dot"></span>
            <span class="signal-text">系统在线</span>
          </div>
        </div>
        <!-- 右侧：时间和用户下拉菜单 -->
        <div class="header-right">
          <!-- 当前时间显示 -->
          <div class="header-time">{{ currentTime }}</div>
          <!-- 用户头像下拉菜单 -->
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="header-avatar">
              <img v-if="userInfo && userInfo.avatar" :src="getAvatarUrl(userInfo.avatar)" class="header-avatar-img" />
              <span v-else>{{ userInfo && userInfo.username ? userInfo.username[0].toUpperCase() : 'U' }}</span>
            </div>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="profile"><i class="el-icon-user"></i> 个人信息</el-dropdown-item>
              <el-dropdown-item command="password"><i class="el-icon-lock"></i> 修改密码</el-dropdown-item>
              <el-dropdown-item command="logout" divided><i class="el-icon-switch-button"></i> 退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </header>

      <!-- 主内容区域：渲染子路由组件 -->
      <main class="main-content">
        <router-view />
      </main>
    </div>

    <!-- 修改密码对话框 -->
    <el-dialog title="修改密码" :visible.sync="pwdVisible" width="400px">
      <!-- 密码修改表单 -->
      <el-form :model="pwdForm" :rules="pwdRules" ref="pwdForm" label-width="80px">
        <!-- 原密码输入框 -->
        <el-form-item label="原密码" prop="oldPassword">
          <el-input type="password" v-model="pwdForm.oldPassword" show-password />
        </el-form-item>
        <!-- 新密码输入框 -->
        <el-form-item label="新密码" prop="newPassword">
          <el-input type="password" v-model="pwdForm.newPassword" show-password />
        </el-form-item>
        <!-- 确认密码输入框 -->
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input type="password" v-model="pwdForm.confirmPassword" show-password />
        </el-form-item>
      </el-form>
      <!-- 对话框底部按钮 -->
      <div slot="footer">
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" @click="submitChangePwd">确认修改</el-button>
      </div>
    </el-dialog>

    <!-- 个人信息对话框 -->
    <el-dialog title="个人信息" :visible.sync="profileVisible" width="500px">
      <!-- 个人信息展示内容 -->
      <div class="profile-content">
        <!-- 用户大头像：优先显示上传的头像 -->
        <img v-if="userInfo && userInfo.avatar" :src="getAvatarUrl(userInfo.avatar)" class="profile-avatar-img" />
        <div v-else class="profile-avatar">
          {{ userInfo && userInfo.username ? userInfo.username[0].toUpperCase() : 'U' }}
        </div>
        <!-- 用户详细信息列表 -->
        <div class="profile-info">
          <!-- 用户名行 -->
          <div class="info-row">
            <span class="info-label">用户名：</span>
            <span class="info-value">{{ userInfo?.username || '-' }}</span>
          </div>
          <!-- 实名行 -->
          <div class="info-row">
            <span class="info-label">实名：</span>
            <span class="info-value">{{ userInfo?.realName || '-' }}</span>
          </div>
          <!-- 角色行 -->
          <div class="info-row">
            <span class="info-label">角色：</span>
            <span class="info-value">
              <el-tag :type="userInfo?.role === 'ADMIN' ? 'danger' : 'default'" size="mini">
                {{ userInfo?.role === 'ADMIN' ? '管理员' : '普通用户' }}
              </el-tag>
            </span>
          </div>
          <!-- 邮箱行 -->
          <div class="info-row">
            <span class="info-label">邮箱：</span>
            <span class="info-value">{{ userInfo?.email || '-' }}</span>
          </div>
          <!-- 电话号码行 -->
          <div class="info-row">
            <span class="info-label">电话号码：</span>
            <span class="info-value">{{ userInfo?.phone || '-' }}</span>
          </div>
          <!-- 注册时间行 -->
          <div class="info-row">
            <span class="info-label">注册时间：</span>
            <span class="info-value">{{ formatTime(userInfo?.createTime) }}</span>
          </div>
        </div>
      </div>
      <!-- 对话框底部按钮 -->
      <div slot="footer">
        <el-button type="primary" @click="profileVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mapGetters, mapMutations } from 'vuex'
import { authApi } from '@/api'
import dayjs from 'dayjs'

/**
 * Layout 布局组件
 * 应用主布局，包含侧边栏、顶部导航和内容区域
 * 提供用户菜单、密码修改、个人信息展示等功能
 */
export default {
  name: 'Layout',
  data() {
    return {
      currentTime: '', // 当前时间显示
      pwdVisible: false, // 密码修改对话框显示状态
      profileVisible: false, // 个人信息对话框显示状态
      pwdForm: { oldPassword: '', newPassword: '', confirmPassword: '' }, // 密码表单数据
      pwdRules: { // 密码表单验证规则
        oldPassword: [{ required: true, message: '请输入原密码' }],
        newPassword: [{ required: true, message: '请输入新密码' }, { min: 6, message: '至少 6 位' }],
        confirmPassword: [{ required: true, message: '请确认新密码' },
          { validator: (rule, val, cb) => val !== this.pwdForm.newPassword ? cb('两次密码不一致') : cb() }]
      }
    }
  },
  computed: {
    // 从 Vuex 获取用户信息和是否管理员
    ...mapGetters(['userInfo', 'isAdmin']),
    // 侧边栏是否折叠
    collapsed() { return this.$store.state.sidebarCollapsed },
    // 菜单项列表：根据管理员权限动态生成
    menuItems() {
      const items = [
        { path: '/dashboard', title: '数据总览', icon: 'el-icon-data-analysis' },
        { path: '/scene', title: '场景管理', icon: 'el-icon-location' },
        { path: '/optical', title: '光学数据', icon: 'el-icon-camera' },
        { path: '/acoustic', title: '声学数据', icon: 'el-icon-headset' },
        { path: '/analysis', title: '分析结果', icon: 'el-icon-data-line' }
      ]
      // 管理员才显示用户管理菜单
      if (this.isAdmin) items.push({ path: '/users', title: '用户管理', icon: 'el-icon-user' })
      return items
    }
  },
  mounted() {
    // 组件挂载时更新时间并启动定时器
    this.updateTime()
    this.timer = setInterval(this.updateTime, 1000)
  },
  beforeDestroy() { clearInterval(this.timer) }, // 组件销毁前清除定时器
  methods: {
    // 映射 Vuex mutations
    ...mapMutations(['TOGGLE_SIDEBAR']),
    // 切换侧边栏折叠/展开状态
    toggleSidebar() { this.TOGGLE_SIDEBAR() },
    // 更新当前时间显示
    updateTime() { this.currentTime = dayjs().format('YYYY-MM-DD HH:mm:ss') },
    // 格式化时间显示
    formatTime(time) {
      if (!time) return '-'
      return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
    },
    // 获取头像 URL
    getAvatarUrl(avatarPath) {
      if (!avatarPath) return ''
      if (avatarPath.startsWith('http')) return avatarPath
      return '/api' + avatarPath
    },
    // 处理用户下拉菜单命令
    handleCommand(cmd) {
      if (cmd === 'logout') {
        // 退出登录确认
        this.$confirm('确定退出登录？', '提示', { type: 'warning' }).then(() => {
          this.$store.dispatch('logout')
          this.$router.push('/login')
        }).catch(() => {})
      } else if (cmd === 'profile') {
        // 显示个人信息
        this.profileVisible = true
      } else if (cmd === 'password') {
        // 显示修改密码
        this.pwdVisible = true
      }
    },
    // 提交修改密码
    submitChangePwd() {
      this.$refs.pwdForm.validate(async valid => {
        if (!valid) return
        await authApi.changePassword(this.pwdForm.oldPassword, this.pwdForm.newPassword)
        this.$message.success('密码修改成功')
        this.pwdVisible = false
        this.$refs.pwdForm.resetFields()
      })
    }
  }
}
</script>

<style lang="scss" scoped>
/* 布局容器：使用 flex 布局占满整个视口高度 */
.layout {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;
  background: $bg-base;
  --sw: #{$sidebar-width};

  /* 侧边栏折叠时的宽度 */
  &.sidebar-collapsed { --sw: #{$sidebar-collapsed}; }
}

// ===== 侧边栏样式 =====
.sidebar {
  width: var(--sw);
  min-width: var(--sw);
  background: $bg-surface;
  border-right: 1px solid $bg-border;
  display: flex;
  flex-direction: column;
  transition: width 0.3s ease, min-width 0.3s ease;
  overflow: hidden;
  position: relative;
  z-index: 100;

  /* 右侧渐变装饰线 */
  &::before {
    content: '';
    position: absolute;
    top: 0;
    right: 0;
    width: 1px;
    height: 100%;
    background: linear-gradient(to bottom, transparent, $primary 40%, $primary 60%, transparent);
    opacity: 0.3;
  }
}

// Logo 区域样式
.sidebar-logo {
  height: $header-height;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 16px;
  border-bottom: 1px solid $bg-border;
  cursor: pointer;
  flex-shrink: 0;
  overflow: hidden;
}

// Logo 图标样式
.logo-icon {
  width: 36px;
  height: 36px;
  flex-shrink: 0;
  background: linear-gradient(135deg, $primary, $primary-dark);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  box-shadow: $shadow-glow;
}

// Logo 标题样式
.logo-title {
  font-family: $font-display;
  font-size: 20px;
  font-weight: 700;
  color: $text-primary;
  letter-spacing: 0.1em;
  white-space: nowrap;
}

// Logo 副标题样式
.logo-sub {
  font-size: 10px;
  color: $text-muted;
  white-space: nowrap;
  letter-spacing: 0.05em;
}

// 侧边栏导航区域
.sidebar-nav {
  flex: 1;
  padding: 12px 8px;
  overflow-y: auto;
  overflow-x: hidden;
}

// 导航项样式
.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: $radius-md;
  color: $text-secondary;
  font-size: 14px;
  transition: $transition;
  margin-bottom: 2px;
  white-space: nowrap;
  text-decoration: none;
  cursor: pointer;

  /* 悬停效果 */
  &:hover {
    background: $bg-hover;
    color: $text-primary;
  }

  /* 激活状态样式 */
  &.active {
    background: rgba($primary, 0.15);
    color: $primary-light;
    border-left: 3px solid $primary;
    padding-left: 9px;

    .nav-icon { color: $primary-light; }
  }
}

// 导航图标
.nav-icon {
  font-size: 18px;
  flex-shrink: 0;
  width: 20px;
  text-align: center;
}

// 导航标签
.nav-label { flex: 1; overflow: hidden; text-overflow: ellipsis; }

// 导航徽章（提示数字）
.nav-badge {
  background: $accent;
  color: #fff;
  font-size: 10px;
  padding: 1px 6px;
  border-radius: 10px;
}

// 侧边栏底部区域
.sidebar-footer {
  padding: 12px 8px;
  border-top: 1px solid $bg-border;
  display: flex;
  align-items: center;
  gap: 8px;
  overflow: hidden;
}

// 用户信息卡片
.user-info {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  overflow: hidden;
}

// 用户头像
.user-avatar {
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  background: linear-gradient(135deg, $primary, $accent);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 14px;
}

// 侧边栏底部用户头像图片
.user-avatar-img {
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  border-radius: 50%;
  object-fit: cover;
}

// 用户名
.user-name {
  font-size: 13px;
  color: $text-primary;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

// 用户角色
.user-role {
  font-size: 11px;
  color: $text-muted;
  font-family: $font-mono;
}

// 折叠按钮样式
.collapse-btn {
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  background: $bg-card;
  border: 1px solid $border-color;
  border-radius: $radius-sm;
  color: $text-muted;
  cursor: pointer;
  transition: $transition;
  display: flex;
  align-items: center;
  justify-content: center;

  /* 悬停效果 */
  &:hover { background: $bg-hover; color: $text-primary; }
}

// ===== 主内容区域 =====
.main-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-width: 0; // 防止内容溢出
}

// 顶部导航栏
.header {
  height: $header-height;
  background: $bg-surface;
  border-bottom: 1px solid $bg-border;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  flex-shrink: 0;
}

// 头部左侧区域
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

// 页面标题
.breadcrumb-title {
  font-family: $font-display;
  font-size: 18px;
  font-weight: 600;
  color: $text-primary;
  letter-spacing: 0.05em;
}

// 系统状态指示器
.header-signal {
  display: flex;
  align-items: center;
  gap: 6px;
}

// 信号指示灯圆点
.signal-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: $success;
  animation: blink 2s ease infinite;
}

// 闪烁动画
@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

// 状态文本
.signal-text {
  font-family: $font-mono;
  font-size: 11px;
  color: $success;
}

// 头部右侧区域
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

// 时间显示
.header-time {
  font-family: $font-mono;
  font-size: 12px;
  color: $text-muted;
  letter-spacing: 0.05em;
}

// 用户头像按钮
.header-avatar {
  width: 34px;
  height: 34px;
  background: linear-gradient(135deg, $primary, $accent);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  cursor: pointer;
  transition: $transition;
  overflow: hidden;
  /* 悬停发光效果 */
  &:hover { box-shadow: $shadow-glow; }
}

// 右上角头像图片
.header-avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

// 主内容区域
.main-content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 24px;
  background: $bg-base;
  min-height: 0; // 允许内容收缩
}

// ===== 个人信息弹窗样式 =====
.profile-content {
  display: flex;
  gap: 24px;
  padding: 20px;
  background: linear-gradient(135deg, rgba($primary, 0.05), rgba($accent, 0.05));
  border-radius: 12px;
}

// 个人信息大头像
.profile-avatar {
  width: 100px;
  height: 100px;
  flex-shrink: 0;
  background: linear-gradient(135deg, $primary, $accent);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 40px;
  box-shadow: 0 4px 12px rgba($primary, 0.3);
}

// 个人信息头像图片
.profile-avatar-img {
  width: 100px;
  height: 100px;
  flex-shrink: 0;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 4px 12px rgba($primary, 0.3);
}

// 个人信息详情区域
.profile-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

// 信息行样式
.info-row {
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 28px;
  padding: 8px 12px;
  background: rgba(#fff, 0.6);
  border-radius: 6px;
  border-left: 3px solid $primary;
  transition: all 0.2s ease;

  /* 悬停效果 */
  &:hover {
    background: rgba(#fff, 0.9);
    transform: translateX(4px);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  }
}

// 信息标签
.info-label {
  font-size: 14px;
  color: $text-muted;
  min-width: 80px;
  font-weight: 500;
  font-family: $font-mono;
}

// 信息值
.info-value {
  font-size: 15px;
  color: #2c3e50;
  font-weight: 600;
  word-break: break-all;
  letter-spacing: 0.3px;
}
</style>
