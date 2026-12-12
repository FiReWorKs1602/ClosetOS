<script setup lang="ts">
import { ref } from 'vue'

import SplashScreen from './components/SplashScreen.vue'
import SideNavigationBar from './components/SideNavigationBar.vue'


// 刚打开软件时，默认显示开机动画
const showSplash = ref(true)

// 当 SplashScreen 里的 setTimeout 3.5秒倒计时结束时，会触发这个函数
const onSplashDone = () => {
  showSplash.value = false // 把开机动画关掉，主界面就会显示出来
}


//side bar
const isSidebarClosed = ref(true);

const handleSidebarToggle = (isClosed: boolean) => {
  isSidebarClosed.value = isClosed;
};


</script>

<template>
  <!-- 如果 showSplash 是 true，就显示开机动画，并监听它完成的事件 -->
  <SplashScreen v-if="showSplash" @splash-complete="onSplashDone" />
  
  <!-- 如果开机动画结束了，就显示你的主要软件界面 -->
  <div v-else class="app-layout">
    <SideNavigationBar @toggle="handleSidebarToggle"/>
    <main :class="['main-content', {'sidebar-open': !isSidebarClosed}]">
      <router-view />
    </main>
    
  </div>
  
</template>

<style>
html, body {
  margin: 0;
  padding: 0;
  width: 100vw;
  height: 100vh;
  /* Optional: prevents scrollbars from appearing on the main window */
  overflow: hidden; 
}

#app {
  width: 100%;
  height: 100%;
}

.app-layout {
  display: flex;
  width: 100%;
  height: 100%;
}

.main-content {
  margin-left: 85px; 
  width: 100%;
  height: 100%;
  overflow-y: auto;
  transition: all 0.3s ease;
}

.main-content.sidebar-open {
  margin-left: 200px;
  width: calc(100% - 200px);
}
</style>