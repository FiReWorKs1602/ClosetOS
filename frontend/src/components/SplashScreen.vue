<template>
  <!-- 最外层容器 -->
  <div id="splash-screen">
    
    <!-- 第一步：Logo 区域 -->
    <div id="logo-wrapper" :class="{ 'is-visible': showLogo }">
      <!-- 静态光晕 -->
      <div id="glow"></div>
      
      <!-- SVG Logo -->
      <svg id="svg-icon" width="120" height="120" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
        <rect x="2" y="2" width="44" height="44" rx="12" fill="#1a1916"/>
        <path d="M24 10 C24 10 24 7 27 7 C30 7 30 10 30 10" stroke="white" stroke-width="1.8" stroke-linecap="round" fill="none"/>
        <path d="M24 10 L14 28 L34 28 Z" stroke="white" stroke-width="1.6" stroke-linejoin="round" fill="none"/>
        <line x1="11" y1="28" x2="37" y2="28" stroke="white" stroke-width="1.8" stroke-linecap="round"/>
        <text x="24" y="40" text-anchor="middle" fill="white" font-size="7.5" font-weight="600" letter-spacing="1.5" font-family="'DM Mono', monospace">COS</text>
      </svg>
    </div>

    <!-- 第二步：软件名称区域 -->
    <div id="app-name" :class="{ 'is-visible': showText }">
      Closet OS
    </div>
      
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'


const emit = defineEmits(['splash-complete'])

// 控制动画的开关
const showLogo = ref(false)
const showText = ref(false)

onMounted(() => {
  // 1. 100毫秒后，触发 Logo 动画
  setTimeout(() => {
    showLogo.value = true
  }, 100)

  // 2. 800毫秒后，触发文字动画
  setTimeout(() => {
    showText.value = true
  }, 800)

  // 3. 【新增】3500毫秒 (3.5秒) 后，告诉主程序动画结束了！
  setTimeout(() => {
    emit('splash-complete')
  }, 3500)
})
</script>

<style scoped>
/* =========================================
   1. 整体页面排版 (外层黑底)
========================================= */
#splash-screen {
  position: fixed;   /* 固定在屏幕上 */
  top: 0; left: 0; right: 0; bottom: 0; /* 铺满全屏 */
  z-index: 50;       /* 保证在最上层 */
  background-color: #0b0b0c; /* 高级黑背景 */
  
  /* 居中三剑客 */
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

/* =========================================
   2. Logo 区域样式与动画
========================================= */
#logo-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 40px;

  /* 【动画初始状态】隐藏、向下偏移一点点、缩小一点点 */
  opacity: 0;
  transform: translateY(20px) scale(0.95);
  
  /* 告诉浏览器：如果有变化，用 1.5 秒的时间慢慢过渡 */
  transition: all 1.5s cubic-bezier(0.2, 0.8, 0.2, 1);
}

/* 当 Vue 给它加上 is-visible 时，变成下面的样子（触发动画） */
#logo-wrapper.is-visible {
  opacity: 1;
  transform: translateY(0) scale(1);
}

/* 光晕样式 */
#glow {
  position: absolute;
  width: 112px;
  height: 112px;
  background-color: white;
  opacity: 0.4;
  filter: blur(40px); /* 模糊效果 */
  border-radius: 50%; /* 变成圆形 */
}

/* 保证 SVG 显示在光晕上方 */
#svg-icon {
  position: relative;
  z-index: 10;
}

/* =========================================
   3. 软件名称样式与动画
========================================= */
#app-name {
  color: white;
  font-size: 36px;
  font-weight: bold;
  letter-spacing: 0.4em; /* 字间距 */

  /* 【动画初始状态】隐藏、带有模糊效果 */
  opacity: 0;
  filter: blur(4px);
  
  /* 这里的文字过渡时间是 1 秒 */
  transition: all 1s ease-out;
}

/* 当 Vue 给它加上 is-visible 时，显示出来（触发动画） */
#app-name.is-visible {
  opacity: 1;
  filter: blur(0);
}
</style>