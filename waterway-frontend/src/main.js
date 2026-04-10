import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import './assets/css/global.scss'
import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
import VueECharts from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'

dayjs.locale('zh-cn')

use([CanvasRenderer, BarChart, LineChart, PieChart,
     TitleComponent, TooltipComponent, LegendComponent, GridComponent])

Vue.component('v-chart', VueECharts)
Vue.use(ElementUI, { size: 'small' })

Vue.config.productionTip = false

// 全局过滤器
Vue.filter('formatDate', (val, fmt = 'YYYY-MM-DD HH:mm') =>
  val ? dayjs(val).format(fmt) : '-'
)
Vue.filter('fileSize', (bytes) => {
  if (!bytes) return '-'
  const kb = bytes / 1024
  if (kb < 1024) return kb.toFixed(1) + ' KB'
  return (kb / 1024).toFixed(2) + ' MB'
})

new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')
