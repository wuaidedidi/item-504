<template>
  <el-dialog
    v-model="dialogVisible"
    :title="room?.name || '房间详情'"
    width="650px"
    :before-close="handleClose"
    class="room-detail-dialog"
    destroy-on-close
  >
    <div class="room-detail-content" v-loading="loading">
      <!-- 房间基本信息 -->
      <div class="room-header">
        <div class="room-badge" :style="{ background: getRoomColor(room?.type) }">
          <span class="room-number">{{ room?.roomNumber || room?.room_number }}</span>
        </div>
        <div class="room-title-info">
          <h3 class="room-title">{{ room?.name }}</h3>
          <div class="room-tags">
            <el-tag size="small" :type="getTypeTagType(room?.type)">{{ room?.type }}</el-tag>
            <span class="room-area">{{ room?.area }} ㎡</span>
          </div>
        </div>
      </div>

      <!-- 房间详细信息卡片 -->
      <div class="info-cards">
        <div class="info-card">
          <div class="info-card-icon" style="background: linear-gradient(135deg, #4CAF50, #2E7D32);">
            <el-icon><Location /></el-icon>
          </div>
          <div class="info-card-content">
            <span class="info-label">位置坐标</span>
            <span class="info-value">X: {{ getX(room) }}, Y: {{ getY(room) }}</span>
          </div>
        </div>
        <div class="info-card">
          <div class="info-card-icon" style="background: linear-gradient(135deg, #2196F3, #1565C0);">
            <el-icon><Grid /></el-icon>
          </div>
          <div class="info-card-content">
            <span class="info-label">尺寸大小</span>
            <span class="info-value">{{ room?.width }} × {{ room?.height }}</span>
          </div>
        </div>
      </div>

      <!-- 人员列表 -->
      <div class="persons-section">
        <div class="section-header">
          <div class="section-title">
            <el-icon><User /></el-icon>
            <span>入驻人员</span>
          </div>
          <el-tag size="small" round>{{ persons.length }} 人</el-tag>
        </div>
        
        <div v-if="persons.length > 0" class="persons-list">
          <PersonCard
            v-for="person in persons"
            :key="person.id"
            :person="person"
          />
        </div>
        <div v-else class="empty-persons">
          <el-empty description="该房间暂无入驻人员" :image-size="60" />
        </div>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button type="primary" @click="handleClose">关闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { personApi } from '../api'
import PersonCard from './PersonCard.vue'

const props = defineProps({
  room: {
    type: Object,
    default: null
  },
  visible: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['close'])

const dialogVisible = computed({
  get: () => props.visible,
  set: (val) => {
    if (!val) emit('close')
  }
})

const persons = ref([])
const loading = ref(false)

// 获取坐标（兼容多种字段名）
const getX = (r) => r?.xposition ?? r?.xPosition ?? r?.x_position ?? '-'
const getY = (r) => r?.yposition ?? r?.yPosition ?? r?.y_position ?? '-'

// 获取房间颜色
const getRoomColor = (type) => {
  const colorMap = {
    '办公室': 'linear-gradient(135deg, #4CAF50, #2E7D32)',
    '会议室': 'linear-gradient(135deg, #2196F3, #1565C0)',
    '卫生间': 'linear-gradient(135deg, #9C27B0, #6A1B9A)',
    '休息室': 'linear-gradient(135deg, #FF9800, #E65100)',
    '走廊': 'linear-gradient(135deg, #607D8B, #37474F)'
  }
  return colorMap[type] || 'linear-gradient(135deg, #78909C, #455A64)'
}

// 根据房间类型获取标签类型
const getTypeTagType = (type) => {
  const typeMap = {
    '办公室': 'success',
    '会议室': 'primary',
    '卫生间': 'warning',
    '休息室': 'info',
    '走廊': ''
  }
  return typeMap[type] || ''
}

// 加载人员列表
const loadPersons = async () => {
  if (!props.room?.id) return
  
  loading.value = true
  try {
    persons.value = await personApi.getList(props.room.id)
  } catch (error) {
    console.error('加载人员失败:', error)
    persons.value = []
  } finally {
    loading.value = false
  }
}

// 关闭弹窗
const handleClose = () => {
  emit('close')
}

// 监听房间变化加载人员
watch(() => props.room, (newRoom) => {
  if (newRoom) {
    loadPersons()
  } else {
    persons.value = []
  }
}, { immediate: true })
</script>

<style scoped>
.room-detail-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 房间头部 */
.room-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.room-badge {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.room-number {
  color: white;
  font-size: 18px;
  font-weight: 700;
}

.room-title-info {
  flex: 1;
}

.room-title {
  margin: 0 0 8px 0;
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.room-tags {
  display: flex;
  align-items: center;
  gap: 12px;
}

.room-area {
  font-size: 14px;
  color: #888;
  font-weight: 500;
}

/* 信息卡片 */
.info-cards {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.info-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: #f8f9fa;
  border-radius: 12px;
}

.info-card-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
}

.info-card-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.info-label {
  font-size: 11px;
  color: #888;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

/* 人员区域 */
.persons-section {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 16px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.section-title .el-icon {
  font-size: 18px;
  color: #667eea;
}

.persons-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.empty-persons {
  padding: 16px 0;
}

/* 底部按钮 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
}

.dialog-footer .el-button {
  min-width: 100px;
}
</style>
