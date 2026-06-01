<template>
  <div class="ai-avatar-fallback" :class="type">
    <span v-if="type === 'food'">🐱</span>
    <span v-else-if="type === 'food-agent'">🗺️</span>
    <span v-else>🐱</span>
  </div>
</template>

<script setup>
defineProps({
  type: {
    type: String,
    default: 'default'
  }
})
</script>

<style scoped>
.ai-avatar-fallback {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  border-radius: 50%;
}

.food {
  background: linear-gradient(45deg, #FFB27A, #FFB6C1);
}

.food-agent {
  background: linear-gradient(45deg, #FFB27A, rgb(203, 108, 35));
}

.default {
  background: linear-gradient(45deg, #FFB27A, #FFB6C1);
}
</style> 