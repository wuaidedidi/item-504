<template>
  <div class="home-container">
    <!-- 左侧导航面板 -->
    <div class="nav-panel card">
      <div class="section-title">楼栋选择</div>
      <div class="building-list" v-loading="buildingLoading">
        <div
          v-for="building in buildings"
          :key="building.id"
          class="building-item"
          :class="{ active: selectedBuilding?.id === building.id }"
          @click="selectBuilding(building)"
        >
          <el-icon class="building-icon"><OfficeBuilding /></el-icon>
          <div class="building-info">
            <span class="building-name">{{ building.name }}</span>
            <span class="building-floors">{{ building.totalFloors }} 层</span>
          </div>
        </div>
      </div>

      <div v-if="selectedBuilding" class="floor-section">
        <div class="section-title">楼层选择</div>
        <div class="floor-list" v-loading="floorLoading">
          <div
            v-for="floor in floors"
            :key="floor.id"
            class="floor-item"
            :class="{ active: selectedFloor?.id === floor.id }"
            @click="selectFloor(floor)"
          >
            <el-icon class="floor-icon"><Rank /></el-icon>
            <span>{{ floor.name }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧平面图区域 -->
    <div class="main-panel card">
      <div class="panel-header">
        <div class="section-title">
          {{ selectedFloor ? selectedFloor.name + ' - 平面图' : '请选择楼层查看平面图' }}
        </div>
        <div v-if="selectedFloor" class="panel-info">
          <el-tag type="info">共 {{ rooms.length }} 个房间</el-tag>
        </div>
      </div>
      
      <!-- D3.js 平面图组件 -->
      <div class="floor-plan-wrapper" v-loading="roomLoading">
        <FloorPlan
          v-if="selectedFloor && rooms.length > 0"
          :rooms="rooms"
          @room-click="handleRoomClick"
        />
        <div v-else-if="selectedFloor && !roomLoading" class="empty-state">
          <el-empty description="该楼层暂无房间数据" />
        </div>
        <div v-else-if="!selectedFloor" class="empty-state welcome">
          <el-icon class="welcome-icon"><OfficeBuilding /></el-icon>
          <h3>欢迎使用平面图展示系统</h3>
          <p>请从左侧选择楼栋和楼层，查看对应的房间布局</p>
        </div>
      </div>
    </div>

    <!-- 房间详情弹窗 -->
    <RoomDetail
      v-if="showRoomDetail"
      :room="selectedRoom"
      :visible="showRoomDetail"
      @close="showRoomDetail = false"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { buildingApi, floorApi, roomApi } from '../api'
import FloorPlan from '../components/FloorPlan.vue'
import RoomDetail from '../components/RoomDetail.vue'

// 数据状态
const buildings = ref([])
const floors = ref([])
const rooms = ref([])

// 选中状态
const selectedBuilding = ref(null)
const selectedFloor = ref(null)
const selectedRoom = ref(null)

// 加载状态
const buildingLoading = ref(false)
const floorLoading = ref(false)
const roomLoading = ref(false)

// 弹窗状态
const showRoomDetail = ref(false)

// 初始化加载楼栋列表
onMounted(async () => {
  await loadBuildings()
})

// 加载楼栋列表
const loadBuildings = async () => {
  buildingLoading.value = true
  try {
    buildings.value = await buildingApi.getList()
  } catch (error) {
    console.error('加载楼栋失败:', error)
  } finally {
    buildingLoading.value = false
  }
}

// 选择楼栋
const selectBuilding = async (building) => {
  selectedBuilding.value = building
  selectedFloor.value = null
  rooms.value = []
  
  floorLoading.value = true
  try {
    floors.value = await floorApi.getList(building.id)
  } catch (error) {
    console.error('加载楼层失败:', error)
  } finally {
    floorLoading.value = false
  }
}

// 选择楼层
const selectFloor = async (floor) => {
  selectedFloor.value = floor
  
  roomLoading.value = true
  try {
    rooms.value = await roomApi.getList(floor.id)
  } catch (error) {
    console.error('加载房间失败:', error)
  } finally {
    roomLoading.value = false
  }
}

// 处理房间点击
const handleRoomClick = (room) => {
  selectedRoom.value = room
  showRoomDetail.value = true
}
</script>

<style scoped>
.home-container {
  display: flex;
  gap: 24px;
  min-height: calc(100vh - 200px);
}

/* 左侧导航面板 */
.nav-panel {
  width: 280px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 24px;
  max-height: calc(100vh - 180px);
  overflow-y: auto;
}

.building-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.building-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 10px;
  background: #f8f9fa;
  cursor: pointer;
  transition: all 0.3s ease;
}

.building-item:hover {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  transform: translateX(4px);
}

.building-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.building-icon {
  font-size: 24px;
  color: #667eea;
}

.building-item.active .building-icon {
  color: white;
}

.building-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.building-name {
  font-weight: 600;
  font-size: 15px;
}

.building-floors {
  font-size: 12px;
  opacity: 0.7;
}

.floor-section {
  border-top: 1px solid #eee;
  padding-top: 16px;
}

.floor-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.floor-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: 8px;
  background: #f8f9fa;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
}

.floor-item:hover {
  background: rgba(102, 126, 234, 0.1);
}

.floor-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.floor-icon {
  color: #667eea;
}

.floor-item.active .floor-icon {
  color: white;
}

/* 右侧主面板 */
.main-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 500px;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.panel-header .section-title {
  margin-bottom: 0;
}

.floor-plan-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  border-radius: 12px;
  padding: 20px;
  min-height: 400px;
}

.empty-state {
  text-align: center;
  color: #666;
}

.empty-state.welcome {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.welcome-icon {
  font-size: 64px;
  color: #667eea;
  opacity: 0.5;
}

.empty-state h3 {
  font-size: 20px;
  color: #333;
  margin: 0;
}

.empty-state p {
  font-size: 14px;
  color: #888;
  margin: 0;
}

/* 响应式布局 */
@media (max-width: 900px) {
  .home-container {
    flex-direction: column;
  }
  
  .nav-panel {
    width: 100%;
    max-height: none;
  }
}
</style>
