<template>
  <div class="home-container">
    <!-- 手绘装饰元素 -->
    <div class="doodle-decorations">
      <div class="doodle doodle-1">🍕</div>
      <div class="doodle doodle-2">🍰</div>
      <div class="doodle doodle-3">🍔</div>
      <div class="doodle doodle-4">🍩</div>
      <div class="doodle doodle-5">🍦</div>
      <div class="doodle doodle-6">🥐</div>
      <div class="doodle doodle-7">🧁</div>
      <div class="doodle doodle-8">🥗</div>
      <div class="star star-1">⭐</div>
      <div class="star star-2">✨</div>
      <div class="star star-3">⭐</div>
      <div class="star star-4">✨</div>
    </div>
    
    <div class="header">
      <div class="title-wrapper">
        <div class="cute-badge">🎯</div>
        <h1 class="main-title">AI 美食探索</h1>
        <div class="title-underline"></div>
      </div>
      <p class="subtitle">发现身边的美味 · 记录每一次相遇</p>
    </div>
    
    <div class="apps-container">
      <div class="app-card card-pink" @click="navigateTo('/food-recommender')">
        <div class="card-corner corner-tl"></div>
        <div class="card-corner corner-tr"></div>
        <div class="card-corner corner-bl"></div>
        <div class="card-corner corner-br"></div>
        
        <div class="app-icon-wrapper">
          <div class="icon-circle pink-circle">
            <div class="app-icon">🐱</div>
          </div>
          <div class="icon-shadow"></div>
        </div>
        
        <div class="app-info">
          <div class="app-title">AI 美食顾问小喵</div>
          <div class="app-desc">快速问答 · 推荐餐厅菜品小吃甜品</div>
          <div class="app-tags">
            <span class="tag">🍜 拉面</span>
            <span class="tag">🍰 甜品</span>
            <span class="tag">🍱 便当</span>
          </div>
        </div>
        
        <div class="app-button pink-btn">
          <span class="btn-text">开始咨询</span>
          <span class="btn-icon">→</span>
        </div>
        
        <div class="card-doodles">
          <span class="mini-food">🍙</span>
          <span class="mini-food">🍡</span>
        </div>
      </div>
      
      <div class="app-card card-blue" @click="navigateTo('/food-explore')">
        <div class="card-corner corner-tl"></div>
        <div class="card-corner corner-tr"></div>
        <div class="card-corner corner-bl"></div>
        <div class="card-corner corner-br"></div>
        
        <div class="app-icon-wrapper">
          <div class="icon-circle blue-circle">
            <div class="app-icon">🗺️</div>
          </div>
          <div class="icon-shadow"></div>
        </div>
        
        <div class="app-info">
          <div class="app-title">美食地图探索 Agent</div>
          <div class="app-desc">自主规划路线 · 搜索餐厅 · 生成行程单</div>
          <div class="app-tags">
            <span class="tag">📍 定位</span>
            <span class="tag">🚶 路线</span>
            <span class="tag">📝 攻略</span>
          </div>
        </div>
        
        <div class="app-button blue-btn">
          <span class="btn-text">开始探索</span>
          <span class="btn-icon">→</span>
        </div>
        
        <div class="card-doodles">
          <span class="mini-food">🍕</span>
          <span class="mini-food">🍔</span>
        </div>
      </div>
    </div>
    
    <!-- 底部装饰波浪 -->
    <div class="wave-decoration">
      <svg viewBox="0 0 1200 120" preserveAspectRatio="none">
        <path d="M0,50 Q300,10 600,50 T1200,50 L1200,120 L0,120 Z" fill="#FFE5E5" opacity="0.3"/>
      </svg>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useHead } from '@vueuse/head'

// 设置页面标题和元数据
useHead({
title: 'AI 美食探索 - 发现身边的美味',
meta: [
{
name: 'description',
content: 'AI 美食探索平台基于人工智能推荐附近美食、特色餐厅、热门小吃和城市必吃榜单，为用户提供个性化美食发现与探索体验。'
},
{
name: 'keywords',
content: 'AI美食地图,美食探索,餐厅推荐,附近美食,特色小吃,城市美食,AI推荐,美食攻略,美食打卡,智能推荐'
}
]
})


const router = useRouter()

const navigateTo = (path) => {
  router.push(path)
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Quicksand:wght@400;500;600;700&family=Fredoka:wght@400;500;600&display=swap');

:root {
  --cute-pink: #FFB6C1;
  --cute-peach: #FFDAB9;
  --cute-yellow: #FFF8DC;
  --cute-blue: #B0E0E6;
  --cute-purple: #E6E6FA;
  --cute-orange: #FFD4A3;
  --text-dark: #5A4A42;
  --text-light: #8B7355;
}

.home-container {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  height: 100vh;
  background: linear-gradient(135deg, #FFF5E6 0%, #FFE8D6 50%, #FFF0F5 100%);
  position: relative;
  overflow: hidden;
}

.doodle-decorations {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
}

.doodle {
  position: absolute;
  font-size: 2.5rem;
  opacity: 0.3;
  animation: float 8s ease-in-out infinite;
  filter: drop-shadow(2px 2px 4px rgba(0, 0, 0, 0.1));
}

.doodle-1 { top: 10%; left: 8%; animation-delay: 0s; }
.doodle-2 { top: 15%; right: 12%; animation-delay: 1s; }
.doodle-3 { top: 45%; left: 5%; animation-delay: 2s; }
.doodle-4 { top: 60%; right: 8%; animation-delay: 1.5s; }
.doodle-5 { bottom: 20%; left: 10%; animation-delay: 0.5s; }
.doodle-6 { bottom: 25%; right: 15%; animation-delay: 2.5s; }
.doodle-7 { top: 30%; right: 20%; animation-delay: 1.8s; }
.doodle-8 { bottom: 40%; left: 15%; animation-delay: 0.8s; }

.star {
  position: absolute;
  font-size: 1.5rem;
  opacity: 0.4;
  animation: twinkle 3s ease-in-out infinite;
}

.star-1 { top: 20%; left: 25%; animation-delay: 0s; }
.star-2 { top: 35%; right: 30%; animation-delay: 1s; }
.star-3 { bottom: 30%; left: 20%; animation-delay: 0.5s; }
.star-4 { bottom: 45%; right: 25%; animation-delay: 1.5s; }

.header {
  padding: 30px 20px 20px;
  text-align: center;
  position: relative;
  z-index: 2;
}

.title-wrapper {
  position: relative;
  display: inline-block;
}

.cute-badge {
  position: absolute;
  top: -10px;
  right: -20px;
  font-size: 1.5rem;
  animation: bounce 2s ease-in-out infinite;
}

.main-title {
  font-family: 'Fredoka', sans-serif;
  font-size: 2.8rem;
  font-weight: 600;
  color: var(--text-dark);
  margin-bottom: 10px;
  text-shadow: 
    3px 3px 0px rgba(255, 182, 193, 0.3),
    -1px -1px 0px rgba(255, 255, 255, 0.8);
  letter-spacing: 1px;
}

.title-underline {
  height: 6px;
  width: 100%;
  background: linear-gradient(90deg, transparent, var(--cute-pink), var(--cute-orange), transparent);
  border-radius: 10px;
  margin-top: 10px;
  position: relative;
}

.title-underline::before,
.title-underline::after {
  content: '✨';
  position: absolute;
  top: -8px;
  font-size: 1.2rem;
}

.title-underline::before { left: 10%; }
.title-underline::after { right: 10%; }

.subtitle {
  font-family: 'Quicksand', sans-serif;
  font-size: 1rem;
  color: var(--text-light);
  margin-top: 8px;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.apps-container {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 30px;
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
  position: relative;
  z-index: 2;
}

.app-card {
  width: 340px;
  background: white;
  border-radius: 25px;
  padding: 25px 20px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  box-shadow: 
    0 10px 30px rgba(0, 0, 0, 0.08),
    0 0 0 3px rgba(255, 255, 255, 0.5);
}

.card-pink {
  background: linear-gradient(135deg, #FFF5F7 0%, #FFE8EC 100%);
}

.card-blue {
  background: linear-gradient(135deg, #F0F8FF 0%, #E6F3FF 100%);
}

.card-corner {
  position: absolute;
  width: 20px;
  height: 20px;
  border: 3px solid;
  border-radius: 5px;
}

.card-pink .card-corner { border-color: var(--cute-pink); }
.card-blue .card-corner { border-color: var(--cute-blue); }

.corner-tl { top: 10px; left: 10px; border-right: none; border-bottom: none; }
.corner-tr { top: 10px; right: 10px; border-left: none; border-bottom: none; }
.corner-bl { bottom: 10px; left: 10px; border-right: none; border-top: none; }
.corner-br { bottom: 10px; right: 10px; border-left: none; border-top: none; }

.app-card:hover {
  transform: translateY(-12px) rotate(-2deg);
  box-shadow: 
    0 20px 40px rgba(0, 0, 0, 0.12),
    0 0 0 3px rgba(255, 182, 193, 0.3);
}

.app-card:hover .card-corner {
  animation: cornerPulse 0.6s ease-in-out;
}

.app-icon-wrapper {
  position: relative;
  margin-bottom: 15px;
}

.icon-circle {
  width: 90px;
  height: 90px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 1;
  border: 3px solid white;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.pink-circle {
  background: linear-gradient(135deg, #FFB6C1, #FFC0CB, #FFD4E5);
}

.blue-circle {
  background: linear-gradient(135deg, #B0E0E6, #ADD8E6, #D4E8F0);
}

.app-icon {
  font-size: 3rem;
  filter: drop-shadow(2px 2px 4px rgba(0, 0, 0, 0.1));
}

.icon-shadow {
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 80%;
  height: 15px;
  background: radial-gradient(ellipse, rgba(0, 0, 0, 0.15), transparent);
  border-radius: 50%;
  z-index: 0;
}

.app-info {
  text-align: center;
  margin-bottom: 15px;
  width: 100%;
}

.app-title {
  font-family: 'Fredoka', sans-serif;
  font-size: 1.5rem;
  font-weight: 600;
  color: var(--text-dark);
  margin-bottom: 8px;
  letter-spacing: 0.5px;
}

.app-desc {
  font-family: 'Quicksand', sans-serif;
  font-size: 0.9rem;
  color: var(--text-light);
  line-height: 1.5;
  margin-bottom: 10px;
}

.app-tags {
  display: flex;
  gap: 6px;
  justify-content: center;
  flex-wrap: wrap;
  margin-top: 10px;
}

.tag {
  font-family: 'Quicksand', sans-serif;
  font-size: 0.8rem;
  padding: 4px 10px;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 12px;
  color: var(--text-light);
  border: 2px solid rgba(255, 182, 193, 0.3);
  font-weight: 500;
}

.app-button {
  font-family: 'Quicksand', sans-serif;
  color: white;
  padding: 12px 28px;
  border-radius: 22px;
  font-weight: 600;
  font-size: 0.95rem;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  border: none;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
  position: relative;
  overflow: hidden;
}

.pink-btn {
  background: linear-gradient(135deg, #FFB6C1, #FF9AA2);
}

.blue-btn {
  background: linear-gradient(135deg, #87CEEB, #6BB6D6);
}

.app-button:hover {
  transform: scale(1.08);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
}

.btn-text {
  margin-right: 8px;
  letter-spacing: 0.5px;
}

.btn-icon {
  font-size: 1.3rem;
  transition: transform 0.3s;
}

.app-button:hover .btn-icon {
  transform: translateX(5px);
}

.card-doodles {
  position: absolute;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  pointer-events: none;
}

.mini-food {
  position: absolute;
  font-size: 1.5rem;
  opacity: 0.4;
}

.card-doodles .mini-food:nth-child(1) {
  top: 15px;
  right: 20px;
  animation: wiggle 3s ease-in-out infinite;
}

.card-doodles .mini-food:nth-child(2) {
  bottom: 20px;
  left: 20px;
  animation: wiggle 3s ease-in-out infinite 1.5s;
}

.wave-decoration {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  z-index: 1;
}

.wave-decoration svg {
  display: block;
  width: 100%;
  height: 120px;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px) rotate(0deg);
  }
  50% {
    transform: translateY(-20px) rotate(5deg);
  }
}

@keyframes twinkle {
  0%, 100% {
    opacity: 0.4;
    transform: scale(1);
  }
  50% {
    opacity: 0.8;
    transform: scale(1.2);
  }
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(0px);
  }
  50% {
    transform: translateY(-10px);
  }
}

@keyframes wiggle {
  0%, 100% {
    transform: rotate(0deg);
  }
  25% {
    transform: rotate(-10deg);
  }
  75% {
    transform: rotate(10deg);
  }
}

@keyframes cornerPulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.2);
  }
}

@media (max-width: 768px) {
  .main-title {
    font-size: 2.8rem;
  }
  
  .subtitle {
    font-size: 1rem;
  }
  
  .apps-container {
    gap: 30px;
    margin: 30px auto 50px;
  }
  
  .app-card {
    width: 100%;
    max-width: 400px;
    padding: 30px 25px;
  }
  
  .icon-circle {
    width: 100px;
    height: 100px;
  }
  
  .app-icon {
    font-size: 3.5rem;
  }
  
  .doodle {
    font-size: 2rem;
  }
}

@media (max-width: 480px) {
  .header {
    padding: 50px 15px 30px;
  }
  
  .main-title {
    font-size: 2.2rem;
  }
  
  .subtitle {
    font-size: 0.9rem;
  }
  
  .apps-container {
    margin: 20px auto 40px;
    padding: 0 15px;
  }
  
  .app-card {
    padding: 25px 20px;
  }
  
  .icon-circle {
    width: 90px;
    height: 90px;
  }
  
  .app-icon {
    font-size: 3rem;
  }
  
  .app-title {
    font-size: 1.5rem;
  }
  
  .app-desc {
    font-size: 0.9rem;
  }
  
  .doodle {
    font-size: 1.8rem;
    opacity: 0.2;
  }
  
  .cute-badge {
    font-size: 1.5rem;
  }
}
</style> 