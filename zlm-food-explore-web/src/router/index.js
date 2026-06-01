import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: {
      title: '首页 - AI 美食探索',
      description: 'AI 美食探索平台基于人工智能技术，为用户提供附近美食推荐、特色餐厅发现、城市美食攻略和个性化美食探索服务，满足您的各种AI对话需求。'
    }
  },
  {
    path: '/food-recommender',
    name: 'FoodRecommender',
    component: () => import('../views/FoodRecommender.vue'),
    meta: {
      title: 'AI美食顾问小喵 - AI 美食探索',
      description: 'AI美食顾问小喵根据用户口味偏好、预算和场景需求，智能推荐特色餐厅、热门美食和个性化用餐方案。'
    }
  },
  {
    path: '/food-explore',
    name: 'FoodExploreAgent',
    component: () => import('../views/FoodExploreAgent.vue'),
    meta: {
      title: '美食地图探索 Agent - AI 美食探索',
      description: '美食地图探索 Agent结合地图定位、用户偏好和智能推荐算法，帮助用户发现附近美食、规划美食路线并生成个性化美食攻略。'
    }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局导航守卫，设置文档标题
router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = to.meta.title
  }
  next()
})

export default router 