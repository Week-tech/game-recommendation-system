import Vue from 'vue'
import App from './App.vue'
import router from './router'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import { setupAxios } from './utils/axios'

Vue.config.productionTip = false

setupAxios()
Vue.use(ElementUI)

new Vue({
  router,
  render: h => h(App),
}).$mount('#app')
