<template>
  <div class="person-card">
    <div class="avatar-wrapper">
      <el-avatar :size="48" :src="person.avatar || defaultAvatar">
        <el-icon :size="24"><User /></el-icon>
      </el-avatar>
    </div>
    <div class="person-info">
      <div class="person-name">{{ person.name }}</div>
      <div class="person-details">
        <el-tag size="small" type="primary" effect="plain">{{ person.position || '职位未知' }}</el-tag>
        <span class="department">{{ person.department || '部门未知' }}</span>
      </div>
      <div class="person-contact" v-if="person.phone || person.email">
        <span v-if="person.phone" class="contact-item">
          <el-icon><Phone /></el-icon>
          {{ person.phone }}
        </span>
        <span v-if="person.email" class="contact-item">
          <el-icon><Message /></el-icon>
          {{ person.email }}
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  person: {
    type: Object,
    required: true
  }
})

// 默认头像（使用姓名首字母）
const defaultAvatar = computed(() => {
  const initial = props.person.name?.[0] || 'U'
  return `data:image/svg+xml,${encodeURIComponent(`
    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">
      <defs>
        <linearGradient id="avatarGradient" x1="0%" y1="0%" x2="100%" y2="100%">
          <stop offset="0%" style="stop-color:#667eea"/>
          <stop offset="100%" style="stop-color:#764ba2"/>
        </linearGradient>
      </defs>
      <circle cx="50" cy="50" r="50" fill="url(#avatarGradient)"/>
      <text x="50" y="55" font-size="40" font-family="Arial, sans-serif" fill="white" text-anchor="middle" dominant-baseline="middle">${initial}</text>
    </svg>
  `)}`
})
</script>

<style scoped>
.person-card {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 14px 16px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.2s ease;
}

.person-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  transform: translateY(-1px);
}

.avatar-wrapper {
  flex-shrink: 0;
}

.avatar-wrapper :deep(.el-avatar) {
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.person-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.person-name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.person-details {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.department {
  font-size: 13px;
  color: #888;
}

.person-contact {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-top: 4px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #666;
}

.contact-item .el-icon {
  font-size: 14px;
  color: #667eea;
}
</style>
