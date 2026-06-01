<template>
  <div class="food-advisor-container">
    <div class="header">
      <div class="back-button" @click="goBack">返回</div>
      <h1 class="title">🐱 美食顾问小喵</h1>
      <div class="chat-id">会话ID: {{ chatId }}</div>
    </div>

    <div class="content-wrapper">
      <div class="chat-area">
        <ChatRoom
          :messages="messages"
          :connection-status="connectionStatus"
          ai-type="food"
          @send-message="sendMessage"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { useHead } from '@vueuse/head'
import ChatRoom from '../components/ChatRoom.vue'
import { chatWithFoodAdvisor } from '../api'

useHead({
  title: 'AI美食顾问小喵 - AI 美食探索',
  meta: [
    { name: 'description', content: '美食顾问小喵，帮你发现城市美味，推荐餐厅小吃甜品奶茶' },
    { name: 'keywords', content: 'AI美食顾问,美食推荐,餐厅推荐,小吃,甜品,奶茶,美食地图' }
  ]
})

const router = useRouter()
const messages = ref([])
const chatId = ref('')
const connectionStatus = ref('disconnected')
let eventSource = null

const generateChatId = () => 'food_' + Math.random().toString(36).substring(2, 10)

const addMessage = (content, isUser) => {
  messages.value.push({ content, isUser, time: new Date().getTime() })
}

const sendMessage = (message) => {
  addMessage(message, true)
  if (eventSource) eventSource.close()

  const aiMessageIndex = messages.value.length
  addMessage('', false)
  connectionStatus.value = 'connecting'

  eventSource = chatWithFoodAdvisor(message, chatId.value)

  eventSource.onmessage = (event) => {
    const data = event.data
    if (data && data !== '[DONE]') {
      if (aiMessageIndex < messages.value.length) {
        messages.value[aiMessageIndex].content += data
      }
    }
    if (data === '[DONE]') {
      connectionStatus.value = 'disconnected'
      eventSource.close()
    }
  }

  eventSource.onerror = () => {
    connectionStatus.value = 'error'
    eventSource.close()
  }
}

const goBack = () => router.push('/')

onMounted(() => {
  chatId.value = generateChatId()
  addMessage('🐱 美食顾问小喵上线啦！\n' +
      '\n' +
      '告诉我：\n' +
      '\n' +
      '📍 你在哪个城市\n' +
      '💰 预算多少\n' +
      '🌶️ 喜欢什么口味\n' +
      '\n' +
      '我会为你推荐最适合的餐厅和美食～', false)
})

onBeforeUnmount(() => {
  if (eventSource) eventSource.close()
})
</script>

<style scoped>
.food-advisor-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #FFF8EA;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: linear-gradient(135deg, #FFB27A, #FFB6C1);
  color: white;
  box-shadow: 0 2px 12px rgba(255, 178, 122, 0.3);
  flex-shrink: 0;
  z-index: 10;
}

.back-button {
  font-size: 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  transition: opacity 0.2s;
  font-weight: 600;
}

.back-button:hover { opacity: 0.8; }
.back-button::before { content: '←'; margin-right: 8px; }

.title {
  font-size: 20px;
  font-weight: 800;
  margin: 0;
  letter-spacing: 0.5px;
}

.chat-id {
  font-size: 13px;
  opacity: 0.8;
  background: rgba(255,255,255,0.2);
  padding: 3px 10px;
  border-radius: 10px;
}

.content-wrapper {
  display: flex;
  flex-direction: column;
  flex: 1;
  overflow: hidden;
}

.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

@media (max-width: 768px) {
  .header { padding: 12px 16px; }
  .title { font-size: 18px; }
  .chat-area { padding: 12px; min-height: calc(100vh - 48px); }
}

@media (max-width: 480px) {
  .header { padding: 10px 12px; }
  .back-button { font-size: 14px; }
  .title { font-size: 16px; }
  .chat-id { display: none; }
  .chat-area { padding: 8px; min-height: calc(100vh - 42px); }
}
</style>
