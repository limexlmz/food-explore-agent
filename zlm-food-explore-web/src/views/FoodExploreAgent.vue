<template>
  <div class="food-explorer-container">
    <div class="header">
      <div class="back-button" @click="goBack">返回</div>
      <h1 class="title">🗺️ 美食地图探索 Agent</h1>
      <div class="placeholder"></div>
    </div>

    <div class="quick-prompts">
      <button v-for="p in quickPrompts" :key="p" class="prompt-chip" @click="sendMessage(p)">{{ p }}</button>
    </div>

    <div class="content-wrapper">
      <div class="chat-area">
        <ChatRoom
          :messages="messages"
          :connection-status="connectionStatus"
          ai-type="food-agent"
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
import { chatWithFoodExploreAgent } from '../api'

useHead({
  title: '美食地图探索 Agent - AI 美食探索',
  meta: [
    { name: 'description', content: '美食地图探索Agent，自主搜索规划美食路线，生成专属美食行程单' },
    { name: 'keywords', content: 'AI美食探索,美食路线规划,餐厅搜索,美食地图,智能体' }
  ]
})

const router = useRouter()
const messages = ref([])
const connectionStatus = ref('disconnected')
let eventSource = null

const quickPrompts = [
  '🍲 帮我推荐上海本帮菜餐厅',
  '🍰 推荐一条甜品探索路线',
  '💰 预算100元吃什么',
  '🌶️ 推荐本地特色辣味小吃',
  '📄 生成今日美食行程单'
]

const addMessage = (content, isUser, type = '') => {
  messages.value.push({ content, isUser, type, time: new Date().getTime() })
}

const sanitizeAgentMessage = (content) => {
  if (!content) return ''
  const cleaned = content
    .replace(/\\n/g, '\n')
    .replace(/https?:\/\/\S+/g, '')
    .replace(/HTTP error fetching URL[^\n。]*/g, '有一个页面暂时访问不太顺利，我会换其它来源继续确认')
    .replace(/Status=\d+/g, '')
    .replace(/任务完成完成|任务结束|Terminated: Reached max steps/g, '')
    .replace(/链接[:：]?\s*/g, '')
    .trim()
  if (!cleaned || cleaned === '思考完成 - 无需行动' || cleaned === '没有工具需要调用') return ''
  return cleaned
}

const sendMessage = (message) => {
  addMessage(message, true, 'user-question')
  if (eventSource) eventSource.close()

  connectionStatus.value = 'connecting'

  let messageBuffer = []
  let lastBubbleTime = Date.now()
  let isFirstResponse = true
  const chineseEndPunctuation = ['。', '！', '？', '…']
  const minBubbleInterval = 800

  const createBubble = (content, type = 'ai-answer') => {
    const safeContent = sanitizeAgentMessage(content)
    if (!safeContent.trim()) return
    const now = Date.now()
    const timeSinceLastBubble = now - lastBubbleTime
    if (isFirstResponse) {
      addMessage(safeContent, false, type)
      isFirstResponse = false
    } else if (timeSinceLastBubble < minBubbleInterval) {
      setTimeout(() => addMessage(safeContent, false, type), minBubbleInterval - timeSinceLastBubble)
    } else {
      addMessage(safeContent, false, type)
    }
    lastBubbleTime = now
    messageBuffer = []
  }

  eventSource = chatWithFoodExploreAgent(message)

  eventSource.onmessage = (event) => {
    const data = event.data
    if (data && data !== '[DONE]') {
      messageBuffer.push(data)
      const combinedText = messageBuffer.join('')
      const lastChar = data.charAt(data.length - 1)
      const hasCompleteSentence = chineseEndPunctuation.includes(lastChar) || data.includes('\n\n')
      const isLongEnough = combinedText.length > 40
      if (hasCompleteSentence || isLongEnough) createBubble(combinedText)
    }
    if (data === '[DONE]') {
      if (messageBuffer.length > 0) createBubble(messageBuffer.join(''), 'ai-final')
      connectionStatus.value = 'disconnected'
      eventSource.close()
    }
  }

  eventSource.onerror = () => {
    connectionStatus.value = 'error'
    if (messageBuffer.length > 0) createBubble(messageBuffer.join(''), 'ai-error')
    eventSource.close()
  }
}

const goBack = () => router.push('/')

onMounted(() => {
  addMessage('你好！我是美食地图探索 Agent 🗺️ 我可以自主搜索餐厅信息、规划美食路线、生成行程单。告诉我你的城市和口味偏好，我来帮你探索！', false)
})

onBeforeUnmount(() => {
  if (eventSource) eventSource.close()
})
</script>

<style scoped>
.food-explorer-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #FFF8EA;
}

.header {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  padding: 12px 20px;
  background: linear-gradient(135deg, #FFB27A,rgb(203, 108, 35));
  color: white;
  box-shadow: 0 2px 12px rgba(122, 78, 45, 0.25);
  flex-shrink: 0;
  z-index: 10;
}

.back-button {
  font-size: 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  transition: opacity 0.2s;
  justify-self: start;
  font-weight: 600;
}

.back-button:hover { opacity: 0.8; }
.back-button::before { content: '←'; margin-right: 8px; }

.title {
  font-size: 20px;
  font-weight: 800;
  margin: 0;
  text-align: center;
  justify-self: center;
  letter-spacing: 0.5px;
}

.placeholder { width: 1px; justify-self: end; }

.quick-prompts {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 10px 16px;
  background: white;
  border-bottom: 2px solid #FFE8A3;
  flex-shrink: 0;
}

.prompt-chip {
  padding: 6px 14px;
  border-radius: 20px;
  border: 2px solid #FFE8A3;
  background: #FFF8EA;
  color: #7A4E2D;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.prompt-chip:hover {
  background: linear-gradient(135deg, #FFB27A, rgb(203, 108, 35));
  border-color: transparent;
  color: white;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 178, 122, 0.35);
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

.footer-container { margin-top: auto; }

@media (max-width: 768px) {
  .header { padding: 12px 16px; }
  .title { font-size: 18px; }
  .quick-prompts { padding: 10px 14px; gap: 6px; }
  .prompt-chip { font-size: 12px; padding: 5px 11px; }
  .chat-area { padding: 12px; min-height: calc(100vh - 48px - 52px - 160px); margin-bottom: 12px; }
}

@media (max-width: 480px) {
  .header { padding: 10px 12px; }
  .back-button { font-size: 14px; }
  .title { font-size: 15px; }
  .chat-area { padding: 8px; min-height: calc(100vh - 42px - 48px - 150px); margin-bottom: 8px; }
}
</style>
