# 内河航道多模态数据库管理系统 - 前端

## 技术栈
- **框架**: Vue 2 + Vue Router 3 + Vuex 3
- **UI组件**: Element UI 2
- **图表**: ECharts 5 + vue-echarts
- **HTTP**: Axios（含JWT拦截器）
- **进度条**: NProgress
- **时间**: Day.js
- **样式**: SCSS + CSS Variables（深海工业风主题）

## 项目结构
```
src/
├── main.js                    # 入口，全局注册
├── App.vue
├── api/
│   └── index.js               # 所有 API 接口（auth/user/scene/optical/acoustic/analysis）
├── assets/css/
│   ├── variables.scss         # 设计变量（颜色/字体/间距）
│   └── global.scss            # 全局样式 + Element UI 主题覆盖
├── components/
│   ├── Layout.vue             # 主布局（侧边栏 + 顶部导航 + 内容区）
│   └── DataTable.vue          # 通用分页表格组件
├── router/index.js            # 路由（含登录守卫）
├── store/index.js             # Vuex（token/userInfo/sidebar状态）
├── utils/request.js           # Axios 封装（JWT注入+错误处理）
└── views/
    ├── auth/Login.vue         # 登录页（声纳雷达动效背景）
    ├── dashboard/Dashboard.vue # 总览（4卡片+3图表）
    ├── scene/SceneList.vue    # 场景管理
    ├── optical/OpticalList.vue # 光学数据（上传/查询/下载）
    ├── acoustic/AcousticList.vue # 声学数据
    ├── analysis/AnalysisList.vue # 分析结果（JSON可视化）
    └── user/UserList.vue      # 用户管理（管理员专属）
```

## 快速启动

### 1. 安装依赖
```bash
npm install
```

### 2. 启动开发服务器
```bash
npm run dev
```
访问 http://localhost:3000

### 3. 构建生产包
```bash
npm run build
```

## 代理配置
`vue.config.js` 已配置代理，将 `/api` 转发到 `http://localhost:8080`，与后端对接无需修改跨域。

## 设计风格
- **主题**：深海工业航道风，深蓝 `#0B1120` 底色 + 信号橙 `#FF6B2B` 强调
- **字体**：标题用 Rajdhani（等宽工业感），正文用 Noto Sans SC，数据用 JetBrains Mono
- **登录页**：声纳雷达扫描动效，网格背景，科技感十足
- **侧边栏**：可折叠，活跃状态有蓝色左侧光带指示
