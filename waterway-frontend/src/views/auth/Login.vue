<template>
  <div class="login-page">
    <!-- 背景动态粒子层 -->
    <div class="bg-layer">
      <div class="grid-lines"></div>
      <div class="radar-ring ring-1"></div>
      <div class="radar-ring ring-2"></div>
      <div class="radar-ring ring-3"></div>
      <div class="sonar-sweep"></div>
    </div>

    <div class="login-container">
      <!-- Logo区域 -->
      <div class="brand">
        <div class="brand-icon">
          <i class="el-icon-ship"></i>
        </div>
        <div class="brand-text">
          <div class="brand-title">IWMS</div>
          <div class="brand-subtitle">内河航道多模态数据管理系统</div>
        </div>
      </div>

      <!-- 表单 -->
      <div class="login-card">
        <div class="card-header">
          <span class="dot dot-red"></span>
          <span class="dot dot-yellow"></span>
          <span class="dot dot-green"></span>
          <span class="card-title">{{ isRegister ? '用户注册 / SIGN UP' : '系统登录 / SIGN IN' }}</span>
        </div>

        <!-- 登录表单 -->
        <el-form v-if="!isRegister" ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form" @submit.native.prevent="handleLogin">
          <el-form-item prop="username">
            <div class="input-group">
              <span class="input-prefix"><i class="el-icon-user"></i></span>
              <el-input v-model="loginForm.username" placeholder="用户名" class="custom-input" />
            </div>
          </el-form-item>

          <el-form-item prop="password">
            <div class="input-group">
              <span class="input-prefix"><i class="el-icon-lock"></i></span>
              <el-input v-model="loginForm.password" type="password" placeholder="密码"
                        class="custom-input" show-password @keyup.enter.native="handleLogin" />
            </div>
          </el-form-item>

          <el-button class="login-btn" :loading="loading" @click="handleLogin">
            <span v-if="!loading">进入系统 →</span>
            <span v-else>验证中...</span>
          </el-button>

          <div class="form-footer">
            <span class="switch-text">还没有账号？<span class="link" @click="toggleMode">立即注册</span></span>
          </div>
        </el-form>

        <!-- 注册表单 -->
        <el-form v-else ref="registerForm" :model="registerForm" :rules="registerRules" class="login-form" @submit.native.prevent="handleRegister">
          <el-form-item prop="username">
            <div class="input-group">
              <span class="input-prefix"><i class="el-icon-user"></i></span>
              <el-input v-model="registerForm.username" placeholder="用户名" class="custom-input" />
            </div>
          </el-form-item>

          <el-form-item prop="realName">
            <div class="input-group">
              <span class="input-prefix"><i class="el-icon-user-solid"></i></span>
              <el-input v-model="registerForm.realName" placeholder="真实姓名" class="custom-input" />
            </div>
          </el-form-item>

          <el-form-item prop="email">
            <div class="input-group">
              <span class="input-prefix"><i class="el-icon-message"></i></span>
              <el-input v-model="registerForm.email" placeholder="邮箱" class="custom-input" />
            </div>
          </el-form-item>

          <el-form-item prop="phone">
            <div class="input-group">
              <span class="input-prefix"><i class="el-icon-phone"></i></span>
              <el-input v-model="registerForm.phone" placeholder="手机号" class="custom-input" />
            </div>
          </el-form-item>

          <el-form-item prop="password">
            <div class="input-group">
              <span class="input-prefix"><i class="el-icon-lock"></i></span>
              <el-input v-model="registerForm.password" type="password" placeholder="密码（至少6位）"
                        class="custom-input" show-password />
            </div>
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <div class="input-group">
              <span class="input-prefix"><i class="el-icon-lock"></i></span>
              <el-input v-model="registerForm.confirmPassword" type="password" placeholder="确认密码"
                        class="custom-input" show-password @keyup.enter.native="handleRegister" />
            </div>
          </el-form-item>

          <el-button class="login-btn" :loading="loading" @click="handleRegister">
            <span v-if="!loading">立即注册 →</span>
            <span v-else>注册中...</span>
          </el-button>

          <div class="form-footer">
            <span class="switch-text">已有账号？<span class="link" @click="toggleMode">立即登录</span></span>
          </div>
        </el-form>
      </div>

      <div class="system-info">
        <span>INLAND WATERWAY MULTIMODAL DATA SYSTEM</span>
        <span class="version">v1.0.0</span>
      </div>
    </div>
  </div>
</template>

<script>
import { authApi } from '@/api'
import { mapActions } from 'vuex'

export default {
  name: 'Login',
  data() {
    // 确认密码验证规则
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.registerForm.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }

    return {
      loading: false,
      isRegister: false, // 是否为注册模式
      loginForm: { username: '', password: '' },
      registerForm: {
        username: '',
        realName: '',
        email: '',
        phone: '',
        password: '',
        confirmPassword: ''
      },
      loginRules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      },
      registerRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
        ],
        phone: [
          { required: true, message: '请输入手机号', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度至少为 6 位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ]
      }
    }
  },
  methods: {
    ...mapActions(['login']),
    // 切换登录/注册模式
    toggleMode() {
      this.isRegister = !this.isRegister
      // 重置表单
      this.$nextTick(() => {
        if (this.isRegister) {
          this.$refs.registerForm?.resetFields()
        } else {
          this.$refs.loginForm?.resetFields()
        }
      })
    },
    // 处理登录
    handleLogin() {
      this.$refs.loginForm.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          const res = await authApi.login(this.loginForm)
          await this.login({ token: res.data.token, userInfo: res.data.userInfo })
          this.$message.success('登录成功')
          this.$router.push('/')
        } catch (e) {
          this.$alert('您输入的密码或用户名有误请重新输入', '登录失败', {
            confirmButtonText: '确定',
            type: 'error'
          })
        } finally {
          this.loading = false
        }
      })
    },
    // 处理注册
    async handleRegister() {
      this.$refs.registerForm.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          const { confirmPassword, ...userData } = this.registerForm
          await authApi.register(userData, userData.password)
          this.$message.success('注册成功，请登录')
          // 切换到登录模式
          this.isRegister = false
          // 填充用户名
          this.loginForm.username = this.registerForm.username
          this.registerForm = {
            username: '',
            realName: '',
            email: '',
            phone: '',
            password: '',
            confirmPassword: ''
          }
        } catch (e) {
          this.$alert(e.response?.data?.message || '注册失败，请稍后重试', '注册失败', {
            confirmButtonText: '确定',
            type: 'error'
          })
        } finally {
          this.loading = false
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  background: $bg-base;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  position: relative;
}

.bg-layer {
  position: fixed;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.grid-lines {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(13,110,253,0.06) 1px, transparent 1px),
    linear-gradient(90deg, rgba(13,110,253,0.06) 1px, transparent 1px);
  background-size: 50px 50px;
}

.radar-ring {
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(13,110,253,0.15);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: pulse-ring 4s ease-out infinite;

  &.ring-1 { width: 400px; height: 400px; animation-delay: 0s; }
  &.ring-2 { width: 700px; height: 700px; animation-delay: 1.3s; }
  &.ring-3 { width: 1000px; height: 1000px; animation-delay: 2.6s; }
}

@keyframes pulse-ring {
  0% { opacity: 0.5; transform: translate(-50%, -50%) scale(0.8); }
  100% { opacity: 0; transform: translate(-50%, -50%) scale(1.1); }
}

.sonar-sweep {
  position: absolute;
  width: 500px;
  height: 500px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  border-radius: 50%;
  background: conic-gradient(
    from 0deg,
    transparent 0deg,
    rgba(13,110,253,0.08) 60deg,
    transparent 60deg
  );
  animation: sweep 6s linear infinite;
}

@keyframes sweep {
  from { transform: translate(-50%, -50%) rotate(0deg); }
  to { transform: translate(-50%, -50%) rotate(360deg); }
}

.login-container {
  position: relative;
  z-index: 10;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 28px;
  width: 420px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 16px;
}

.brand-icon {
  width: 52px;
  height: 52px;
  background: linear-gradient(135deg, $primary, $primary-dark);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
  box-shadow: $shadow-glow;
}

.brand-title {
  font-family: $font-display;
  font-size: 32px;
  font-weight: 700;
  color: $text-primary;
  letter-spacing: 0.1em;
}

.brand-subtitle {
  font-size: 12px;
  color: $text-muted;
  letter-spacing: 0.05em;
  margin-top: 2px;
}

.login-card {
  width: 100%;
  background: $bg-surface;
  border: 1px solid $border-color;
  border-radius: $radius-xl;
  overflow: hidden;
  box-shadow: $shadow-lg, 0 0 60px rgba(13,110,253,0.1);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 20px;
  background: $bg-card;
  border-bottom: 1px solid $bg-border;
}

.dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  &.dot-red { background: #FF5F57; }
  &.dot-yellow { background: #FFBD2E; }
  &.dot-green { background: #28C840; }
}

.card-title {
  margin-left: 8px;
  font-family: $font-mono;
  font-size: 12px;
  color: $text-muted;
  letter-spacing: 0.1em;
}

.login-form {
  padding: 32px 28px 24px;
}

.form-footer {
  margin-top: 16px;
  text-align: center;
}

.switch-text {
  font-size: 13px;
  color: $text-muted;
}

.link {
  color: $primary;
  cursor: pointer;
  font-weight: 500;
  transition: $transition;

  &:hover {
    color: $primary-light;
    text-decoration: underline;
  }
}

.input-group {
  display: flex;
  align-items: center;
  background: $bg-card;
  border: 1px solid $border-color;
  border-radius: $radius-md;
  transition: $transition;
  overflow: hidden;

  &:focus-within {
    border-color: $primary;
    box-shadow: 0 0 0 3px rgba($primary, 0.15);
  }
}

.input-prefix {
  padding: 0 14px;
  color: $text-muted;
  font-size: 16px;
  flex-shrink: 0;
}

.custom-input {
  flex: 1;
  ::v-deep .el-input__inner {
    background: transparent !important;
    border: none !important;
    padding-left: 0 !important;
    height: 44px;
    line-height: 44px;
    font-size: 14px;
    &:focus { box-shadow: none !important; }
  }
}

.login-btn {
  width: 100%;
  height: 46px;
  background: linear-gradient(135deg, $primary, $primary-dark) !important;
  border: none !important;
  border-radius: $radius-md !important;
  color: #fff !important;
  font-size: 15px;
  font-family: $font-display;
  font-weight: 600;
  letter-spacing: 0.08em;
  margin-top: 8px;
  transition: $transition !important;
  box-shadow: $shadow-glow;

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 0 30px rgba($primary, 0.5);
  }
}

.login-footer {
  padding: 14px 28px;
  border-top: 1px solid $bg-border;
  text-align: center;
  font-family: $font-mono;
  font-size: 11px;
  color: $text-muted;
}

.system-info {
  display: flex;
  justify-content: space-between;
  width: 100%;
  font-family: $font-mono;
  font-size: 10px;
  color: $text-muted;
  letter-spacing: 0.05em;
}
</style>
