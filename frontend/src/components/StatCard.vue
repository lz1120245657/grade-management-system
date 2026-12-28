<template>
  <div class="stat-card">
    <div class="tile" :class="'tone-' + tone">
      <el-icon><component :is="icon" /></el-icon>
    </div>
    <div class="meta">
      <div class="label">{{ label }}</div>
      <div class="value">
        {{ value }}<small v-if="suffix">{{ suffix }}</small>
      </div>
      <div v-if="hint" class="hint">{{ hint }}</div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  label: { type: String, default: '' },
  value: { type: [String, Number], default: 0 },
  suffix: { type: String, default: '' },
  icon: { type: [String, Object], default: 'DataLine' },
  tone: { type: String, default: 'blue' },
  hint: { type: String, default: '' }
})
</script>