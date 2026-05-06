<template>
  <div class="floor-plan-container" ref="containerRef">
    <!-- 控制工具栏 -->
    <div class="toolbar">
      <div class="toolbar-group">
        <button class="tool-btn" @click="zoomIn" title="放大">
          <svg viewBox="0 0 24 24" width="18" height="18"><path fill="currentColor" d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"/></svg>
        </button>
        <button class="tool-btn" @click="zoomOut" title="缩小">
          <svg viewBox="0 0 24 24" width="18" height="18"><path fill="currentColor" d="M19 13H5v-2h14v2z"/></svg>
        </button>
        <button class="tool-btn" @click="resetZoom" title="重置视图">
          <svg viewBox="0 0 24 24" width="18" height="18"><path fill="currentColor" d="M12 5V1L7 6l5 5V7c3.31 0 6 2.69 6 6s-2.69 6-6 6-6-2.69-6-6H4c0 4.42 3.58 8 8 8s8-3.58 8-8-3.58-8-8-8z"/></svg>
        </button>
      </div>
      <div class="toolbar-info">
        <span class="zoom-level">缩放: {{ Math.round(currentZoom * 100) }}%</span>
      </div>
    </div>

    <!-- D3.js SVG 画布 -->
    <svg ref="svgRef" class="floor-plan-svg"></svg>
    
    <!-- 工具提示 -->
    <div ref="tooltipRef" class="d3-tooltip"></div>

    <!-- 图例 -->
    <div class="legend">
      <div class="legend-title">
        <svg viewBox="0 0 24 24" width="16" height="16"><path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z"/></svg>
        房间类型
      </div>
      <div class="legend-items">
        <div class="legend-item" v-for="item in legendItems" :key="item.type">
          <span class="legend-color" :style="{ background: item.gradient || item.color }"></span>
          <span class="legend-label">{{ item.label }}</span>
        </div>
      </div>
    </div>

    <!-- 房间统计 -->
    <div class="stats-panel" v-if="roomStats">
      <div class="stat-item">
        <span class="stat-value">{{ roomStats.total }}</span>
        <span class="stat-label">房间总数</span>
      </div>
      <div class="stat-item">
        <span class="stat-value">{{ roomStats.totalArea }}</span>
        <span class="stat-label">总面积 ㎡</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick, computed } from 'vue'
import * as d3 from 'd3'

const props = defineProps({
  rooms: {
    type: Array,
    required: true
  }
})

const emit = defineEmits(['room-click'])

const containerRef = ref(null)
const svgRef = ref(null)
const tooltipRef = ref(null)
const currentZoom = ref(1)

// D3 缩放行为
let zoomBehavior = null
let svgSelection = null
let mainGroup = null

// 图例配置 - 使用渐变色
const legendItems = [
  { type: '办公室', label: '办公室', color: '#4CAF50', gradient: 'linear-gradient(135deg, #4CAF50, #2E7D32)' },
  { type: '会议室', label: '会议室', color: '#2196F3', gradient: 'linear-gradient(135deg, #2196F3, #1565C0)' },
  { type: '卫生间', label: '卫生间', color: '#9C27B0', gradient: 'linear-gradient(135deg, #9C27B0, #6A1B9A)' },
  { type: '休息室', label: '休息室', color: '#FF9800', gradient: 'linear-gradient(135deg, #FF9800, #E65100)' },
  { type: '走廊', label: '走廊', color: '#607D8B', gradient: 'linear-gradient(135deg, #607D8B, #37474F)' },
  { type: '其他', label: '其他', color: '#78909C', gradient: 'linear-gradient(135deg, #78909C, #455A64)' }
]

// 房间统计
const roomStats = computed(() => {
  if (!props.rooms || props.rooms.length === 0) return null
  const total = props.rooms.length
  const totalArea = props.rooms.reduce((sum, r) => sum + (parseFloat(r.area) || 0), 0).toFixed(0)
  return { total, totalArea }
})

// 根据房间类型获取颜色配置
const getColorConfig = (type) => {
  const item = legendItems.find(l => l.type === type)
  return item || { color: '#78909C', gradient: 'linear-gradient(135deg, #78909C, #455A64)' }
}

// 获取坐标（兼容多种字段名）
const getX = (r) => r.xposition ?? r.xPosition ?? r.x_position ?? r.x ?? 0
const getY = (r) => r.yposition ?? r.yPosition ?? r.y_position ?? r.y ?? 0
const getW = (r) => r.width ?? 100
const getH = (r) => r.height ?? 80

// 获取房间类型图标（SVG path）
const getRoomIcon = (type) => {
  const icons = {
    '办公室': {
      // 办公桌 + 电脑图标
      paths: [
        'M4 14h16v2H4v-2z', // 桌面
        'M6 14V8h12v6',     // 桌腿
        'M9 6h6v2H9V6z',    // 显示器
        'M11 8h2v2h-2V8z',  // 显示器底座
      ],
      viewBox: '0 0 24 24'
    },
    '会议室': {
      // 会议桌 + 椅子
      paths: [
        'M12 4c-4.4 0-8 1.8-8 4v4c0 2.2 3.6 4 8 4s8-1.8 8-4V8c0-2.2-3.6-4-8-4z', // 椭圆桌
        'M4 10v2a3 3 0 003 3h10a3 3 0 003-3v-2', // 桌边
        'M7 16v2M17 16v2M12 16v2', // 桌腿
      ],
      viewBox: '0 0 24 24'
    },
    '卫生间': {
      // 洗手间图标
      paths: [
        'M12 2c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z', // 头
        'M12 8c-2.2 0-4 1.8-4 4v6h2v-4h4v4h2v-6c0-2.2-1.8-4-4-4z', // 身体
      ],
      viewBox: '0 0 24 24'
    },
    '休息室': {
      // 沙发图标
      paths: [
        'M21 10V7c0-1.1-.9-2-2-2H5c-1.1 0-2 .9-2 2v3c-1.1 0-2 .9-2 2v5h1.3l.7 1h16l.7-1H21v-5c0-1.1-.9-2-2-2z', // 沙发主体
        'M5 10h14v4H5v-4z', // 座垫
      ],
      viewBox: '0 0 24 24'
    },
    '走廊': {
      // 通道/走廊图标
      paths: [
        'M4 4v16h4V4H4z', // 左墙
        'M16 4v16h4V4h-4z', // 右墙
        'M12 6l-3 3h2v6h-2l3 3 3-3h-2V9h2l-3-3z', // 箭头
      ],
      viewBox: '0 0 24 24'
    },
    '其他': {
      // 通用房间图标
      paths: [
        'M12 3L4 9v12h16V9l-8-6z', // 房子轮廓
        'M10 14h4v6h-4v-6z', // 门
      ],
      viewBox: '0 0 24 24'
    }
  }
  return icons[type] || icons['其他']
}

// 绘制房间内的场景装饰
const drawRoomScene = (roomGroup, d, scale) => {
  const w = getW(d) * scale
  const h = getH(d) * scale
  const type = d.type || '其他'
  
  // 只在房间足够大时绘制场景
  if (w < 60 || h < 50) return

  const sceneGroup = roomGroup.append('g')
    .attr('class', 'room-scene')
    .attr('opacity', 0.4)
    .attr('transform', `translate(${w * 0.1}, ${h * 0.15})`)

  const sceneW = w * 0.35
  const sceneH = h * 0.35
  const iconScale = Math.min(sceneW, sceneH) / 24

  // 根据房间类型绘制不同场景
  if (type === '办公室') {
    // 绘制多个办公桌
    const desks = Math.min(3, Math.floor(w / 80))
    for (let i = 0; i < desks; i++) {
      const deskGroup = sceneGroup.append('g')
        .attr('transform', `translate(${i * (w * 0.28)}, 0)`)
      
      // 桌子
      deskGroup.append('rect')
        .attr('x', 0)
        .attr('y', sceneH * 0.4)
        .attr('width', sceneW * 0.8)
        .attr('height', sceneH * 0.3)
        .attr('fill', 'rgba(255,255,255,0.3)')
        .attr('rx', 2)
      
      // 椅子
      deskGroup.append('circle')
        .attr('cx', sceneW * 0.4)
        .attr('cy', sceneH * 0.85)
        .attr('r', sceneH * 0.15)
        .attr('fill', 'rgba(255,255,255,0.25)')
    }
  } else if (type === '会议室') {
    // 会议桌
    sceneGroup.append('ellipse')
      .attr('cx', w * 0.35)
      .attr('cy', h * 0.3)
      .attr('rx', w * 0.25)
      .attr('ry', h * 0.15)
      .attr('fill', 'rgba(255,255,255,0.3)')
    
    // 环绕的椅子
    const chairCount = Math.min(8, Math.floor(w / 25))
    for (let i = 0; i < chairCount; i++) {
      const angle = (i / chairCount) * Math.PI * 2
      const chairX = w * 0.35 + Math.cos(angle) * w * 0.32
      const chairY = h * 0.3 + Math.sin(angle) * h * 0.22
      sceneGroup.append('circle')
        .attr('cx', chairX)
        .attr('cy', chairY)
        .attr('r', 6)
        .attr('fill', 'rgba(255,255,255,0.25)')
    }
  } else if (type === '卫生间') {
    // 绘制洗手台和隔间
    const units = Math.min(3, Math.floor(w / 50))
    for (let i = 0; i < units; i++) {
      // 洗手台
      sceneGroup.append('rect')
        .attr('x', i * (w * 0.25))
        .attr('y', 0)
        .attr('width', w * 0.2)
        .attr('height', h * 0.15)
        .attr('fill', 'rgba(255,255,255,0.3)')
        .attr('rx', 2)
      
      // 隔间
      sceneGroup.append('rect')
        .attr('x', i * (w * 0.25))
        .attr('y', h * 0.25)
        .attr('width', w * 0.18)
        .attr('height', h * 0.35)
        .attr('fill', 'none')
        .attr('stroke', 'rgba(255,255,255,0.3)')
        .attr('stroke-width', 1)
    }
  } else if (type === '休息室') {
    // 沙发
    sceneGroup.append('rect')
      .attr('x', 0)
      .attr('y', h * 0.1)
      .attr('width', w * 0.5)
      .attr('height', h * 0.25)
      .attr('fill', 'rgba(255,255,255,0.3)')
      .attr('rx', 4)
    
    // 茶几
    sceneGroup.append('rect')
      .attr('x', w * 0.15)
      .attr('y', h * 0.45)
      .attr('width', w * 0.2)
      .attr('height', h * 0.12)
      .attr('fill', 'rgba(255,255,255,0.25)')
      .attr('rx', 2)
      
    // 座椅
    sceneGroup.append('circle')
      .attr('cx', w * 0.6)
      .attr('cy', h * 0.35)
      .attr('r', h * 0.12)
      .attr('fill', 'rgba(255,255,255,0.25)')
  } else if (type === '走廊') {
    // 地板线条
    const lines = Math.min(5, Math.floor(w / 40))
    for (let i = 0; i < lines; i++) {
      sceneGroup.append('line')
        .attr('x1', i * (w * 0.18))
        .attr('y1', 0)
        .attr('x2', i * (w * 0.18))
        .attr('y2', h * 0.6)
        .attr('stroke', 'rgba(255,255,255,0.2)')
        .attr('stroke-width', 1)
        .attr('stroke-dasharray', '4,4')
    }
    
    // 方向箭头
    sceneGroup.append('path')
      .attr('d', `M${w*0.35},${h*0.1} L${w*0.35},${h*0.5} L${w*0.25},${h*0.4} M${w*0.35},${h*0.5} L${w*0.45},${h*0.4}`)
      .attr('stroke', 'rgba(255,255,255,0.3)')
      .attr('stroke-width', 2)
      .attr('fill', 'none')
  }
}

// 缩放控制
const zoomIn = () => {
  if (svgSelection && zoomBehavior) {
    svgSelection.transition().duration(300).call(zoomBehavior.scaleBy, 1.3)
  }
}

const zoomOut = () => {
  if (svgSelection && zoomBehavior) {
    svgSelection.transition().duration(300).call(zoomBehavior.scaleBy, 0.7)
  }
}

const resetZoom = () => {
  if (svgSelection && zoomBehavior) {
    svgSelection.transition().duration(500).call(zoomBehavior.transform, d3.zoomIdentity)
  }
}

// 创建渐变定义
const createGradients = (defs) => {
  legendItems.forEach((item, index) => {
    const gradientId = `gradient-${item.type.replace(/\s/g, '-')}`
    const gradient = defs.append('linearGradient')
      .attr('id', gradientId)
      .attr('x1', '0%')
      .attr('y1', '0%')
      .attr('x2', '100%')
      .attr('y2', '100%')

    // 渐变从亮到暗
    const baseColor = d3.color(item.color)
    gradient.append('stop')
      .attr('offset', '0%')
      .attr('stop-color', baseColor.brighter(0.3))
    gradient.append('stop')
      .attr('offset', '100%')
      .attr('stop-color', baseColor.darker(0.5))
  })

  // 阴影滤镜
  const filter = defs.append('filter')
    .attr('id', 'room-shadow')
    .attr('x', '-20%')
    .attr('y', '-20%')
    .attr('width', '140%')
    .attr('height', '140%')

  filter.append('feDropShadow')
    .attr('dx', 2)
    .attr('dy', 3)
    .attr('stdDeviation', 4)
    .attr('flood-color', 'rgba(0,0,0,0.25)')

  // 高亮发光滤镜
  const glowFilter = defs.append('filter')
    .attr('id', 'room-glow')
    .attr('x', '-50%')
    .attr('y', '-50%')
    .attr('width', '200%')
    .attr('height', '200%')

  glowFilter.append('feGaussianBlur')
    .attr('stdDeviation', 4)
    .attr('result', 'coloredBlur')

  const feMerge = glowFilter.append('feMerge')
  feMerge.append('feMergeNode').attr('in', 'coloredBlur')
  feMerge.append('feMergeNode').attr('in', 'SourceGraphic')
}

// 绘制平面图
const drawFloorPlan = () => {
  if (!svgRef.value || !props.rooms || props.rooms.length === 0) {
    console.log('FloorPlan: 没有房间数据')
    return
  }

  const container = containerRef.value
  const svgWidth = container.clientWidth || 900
  const svgHeight = Math.max(500, container.clientHeight - 60)

  // 清空并设置 SVG
  svgSelection = d3.select(svgRef.value)
  svgSelection.selectAll('*').remove()
  svgSelection
    .attr('width', svgWidth)
    .attr('height', svgHeight)

  // 创建定义（渐变、滤镜等）
  const defs = svgSelection.append('defs')
  createGradients(defs)

  // 创建背景图案
  const pattern = defs.append('pattern')
    .attr('id', 'grid-pattern')
    .attr('width', 20)
    .attr('height', 20)
    .attr('patternUnits', 'userSpaceOnUse')
  
  pattern.append('rect')
    .attr('width', 20)
    .attr('height', 20)
    .attr('fill', '#f8f9fa')
  
  pattern.append('path')
    .attr('d', 'M 20 0 L 0 0 0 20')
    .attr('fill', 'none')
    .attr('stroke', '#e9ecef')
    .attr('stroke-width', 0.5)

  // 主容器组（用于缩放和平移）
  mainGroup = svgSelection.append('g').attr('class', 'main-group')

  // 背景
  mainGroup.append('rect')
    .attr('class', 'floor-background')
    .attr('width', svgWidth * 3)
    .attr('height', svgHeight * 3)
    .attr('x', -svgWidth)
    .attr('y', -svgHeight)
    .attr('fill', 'url(#grid-pattern)')

  // 获取有效房间
  const validRooms = props.rooms.filter(r => {
    const x = getX(r)
    const y = getY(r)
    const w = getW(r)
    const h = getH(r)
    return x != null && y != null && w != null && h != null
  })

  if (validRooms.length === 0) {
    mainGroup.append('text')
      .attr('x', svgWidth / 2)
      .attr('y', svgHeight / 2)
      .attr('text-anchor', 'middle')
      .attr('fill', '#999')
      .attr('font-size', 18)
      .text('暂无房间坐标数据')
    return
  }

  // 计算边界
  const minX = Math.min(...validRooms.map(getX))
  const minY = Math.min(...validRooms.map(getY))
  const maxX = Math.max(...validRooms.map(r => getX(r) + getW(r)))
  const maxY = Math.max(...validRooms.map(r => getY(r) + getH(r)))
  
  const dataWidth = maxX - minX
  const dataHeight = maxY - minY
  const padding = 60
  const availableWidth = svgWidth - padding * 2
  const availableHeight = svgHeight - padding * 2
  const scale = Math.min(availableWidth / dataWidth, availableHeight / dataHeight)
  const scaledWidth = dataWidth * scale
  const scaledHeight = dataHeight * scale
  const offsetX = padding + (availableWidth - scaledWidth) / 2 - minX * scale
  const offsetY = padding + (availableHeight - scaledHeight) / 2 - minY * scale

  // 房间容器
  const roomsContainer = mainGroup.append('g').attr('class', 'rooms-container')

  // 工具提示
  const tooltip = d3.select(tooltipRef.value)

  // 绘制房间
  const roomGroups = roomsContainer.selectAll('.room-group')
    .data(validRooms)
    .enter()
    .append('g')
    .attr('class', 'room-group')
    .attr('transform', d => `translate(${getX(d) * scale + offsetX}, ${getY(d) * scale + offsetY})`)
    .style('cursor', 'pointer')

  // 房间阴影层
  roomGroups.append('rect')
    .attr('class', 'room-shadow')
    .attr('width', d => getW(d) * scale)
    .attr('height', d => getH(d) * scale)
    .attr('rx', 8)
    .attr('fill', 'rgba(0,0,0,0.1)')
    .attr('transform', 'translate(3, 4)')

  // 房间主体
  roomGroups.append('rect')
    .attr('class', 'room-body')
    .attr('width', d => getW(d) * scale)
    .attr('height', d => getH(d) * scale)
    .attr('rx', 8)
    .attr('fill', d => {
      const gradientId = `gradient-${(d.type || '其他').replace(/\s/g, '-')}`
      return `url(#${gradientId})`
    })
    .attr('stroke', d => getColorConfig(d.type).color)
    .attr('stroke-width', 2)
    .attr('opacity', 0)
    .transition()
    .duration(600)
    .delay((d, i) => i * 50)
    .attr('opacity', 1)

  // 房间边框高亮层
  roomGroups.append('rect')
    .attr('class', 'room-highlight')
    .attr('width', d => getW(d) * scale)
    .attr('height', d => getH(d) * scale)
    .attr('rx', 8)
    .attr('fill', 'transparent')
    .attr('stroke', 'transparent')
    .attr('stroke-width', 3)

  // 绘制房间内场景装饰
  roomGroups.each(function(d) {
    drawRoomScene(d3.select(this), d, scale)
  })

  // 房间编号
  roomGroups.append('text')
    .attr('class', 'room-number')
    .attr('x', d => (getW(d) * scale) / 2)
    .attr('y', d => (getH(d) * scale) / 2 - 6)
    .attr('text-anchor', 'middle')
    .attr('dominant-baseline', 'middle')
    .attr('font-size', d => Math.max(11, Math.min(16, (getW(d) * scale) / 5)))
    .attr('font-weight', 700)
    .attr('fill', '#fff')
    .attr('text-shadow', '0 1px 2px rgba(0,0,0,0.3)')
    .text(d => d.roomNumber || d.room_number || '')

  // 房间名称
  roomGroups.append('text')
    .attr('class', 'room-name')
    .attr('x', d => (getW(d) * scale) / 2)
    .attr('y', d => (getH(d) * scale) / 2 + 12)
    .attr('text-anchor', 'middle')
    .attr('dominant-baseline', 'middle')
    .attr('font-size', d => Math.max(9, Math.min(12, (getW(d) * scale) / 7)))
    .attr('fill', 'rgba(255,255,255,0.9)')
    .text(d => {
      const name = d.name || ''
      return name.length > 8 ? name.substring(0, 8) + '...' : name
    })

  // 房间类型小图标
  roomGroups.append('rect')
    .attr('class', 'room-type-badge')
    .attr('x', 6)
    .attr('y', d => getH(d) * scale - 18)
    .attr('width', d => Math.min(50, getW(d) * scale - 12))
    .attr('height', 12)
    .attr('rx', 6)
    .attr('fill', 'rgba(255,255,255,0.2)')

  roomGroups.append('text')
    .attr('class', 'room-type-text')
    .attr('x', 10)
    .attr('y', d => getH(d) * scale - 9)
    .attr('font-size', 8)
    .attr('fill', 'rgba(255,255,255,0.8)')
    .text(d => d.type || '')

  // 交互事件
  roomGroups
    .on('mouseenter', function(event, d) {
      const group = d3.select(this)
      
      // 高亮效果
      group.select('.room-body')
        .transition()
        .duration(200)
        .attr('stroke-width', 4)
        .attr('filter', 'url(#room-glow)')

      group.select('.room-highlight')
        .transition()
        .duration(200)
        .attr('stroke', '#fff')
        .attr('stroke-opacity', 0.8)

      // 轻微放大
      group.transition()
        .duration(200)
        .attr('transform', d => {
          const x = getX(d) * scale + offsetX
          const y = getY(d) * scale + offsetY
          const cx = getW(d) * scale / 2
          const cy = getH(d) * scale / 2
          return `translate(${x - 2}, ${y - 2}) scale(1.02)`
        })

      // 工具提示 - 使用容器相对定位
      const areaText = d.area ? `${d.area} ㎡` : '未知'
      const containerRect = containerRef.value.getBoundingClientRect()
      const tooltipX = event.clientX - containerRect.left + 15
      const tooltipY = event.clientY - containerRect.top + 15
      
      tooltip
        .style('opacity', 1)
        .style('left', tooltipX + 'px')
        .style('top', tooltipY + 'px')
        .html(`
          <div class="tooltip-header">${d.name || '未命名'}</div>
          <div class="tooltip-body">
            <div class="tooltip-row"><span>房号:</span> <strong>${d.roomNumber || d.room_number || '-'}</strong></div>
            <div class="tooltip-row"><span>类型:</span> <strong>${d.type || '-'}</strong></div>
            <div class="tooltip-row"><span>面积:</span> <strong>${areaText}</strong></div>
          </div>
          <div class="tooltip-footer">点击查看详情 →</div>
        `)
    })
    .on('mousemove', function(event) {
      const containerRect = containerRef.value.getBoundingClientRect()
      const tooltipX = event.clientX - containerRect.left + 15
      const tooltipY = event.clientY - containerRect.top + 15
      
      tooltip
        .style('left', tooltipX + 'px')
        .style('top', tooltipY + 'px')
    })
    .on('mouseleave', function(event, d) {
      const group = d3.select(this)
      
      group.select('.room-body')
        .transition()
        .duration(200)
        .attr('stroke-width', 2)
        .attr('filter', null)

      group.select('.room-highlight')
        .transition()
        .duration(200)
        .attr('stroke', 'transparent')

      group.transition()
        .duration(200)
        .attr('transform', d => `translate(${getX(d) * scale + offsetX}, ${getY(d) * scale + offsetY})`)

      tooltip.style('opacity', 0)
    })
    .on('click', function(event, d) {
      // 点击动画
      const group = d3.select(this)
      group.select('.room-body')
        .transition()
        .duration(100)
        .attr('opacity', 0.7)
        .transition()
        .duration(100)
        .attr('opacity', 1)

      emit('room-click', d)
    })

  // 设置缩放行为
  zoomBehavior = d3.zoom()
    .scaleExtent([0.3, 3])
    .on('zoom', (event) => {
      mainGroup.attr('transform', event.transform)
      currentZoom.value = event.transform.k
    })

  svgSelection.call(zoomBehavior)

  // 禁用双击缩放
  svgSelection.on('dblclick.zoom', null)

  console.log('FloorPlan: 绘制完成，共', validRooms.length, '个房间')
}

// 监听房间数据变化
watch(() => props.rooms, () => {
  nextTick(() => {
    setTimeout(drawFloorPlan, 100)
  })
}, { deep: true, immediate: true })

// 初始绘制
onMounted(() => {
  setTimeout(drawFloorPlan, 200)
  window.addEventListener('resize', drawFloorPlan)
})

onUnmounted(() => {
  window.removeEventListener('resize', drawFloorPlan)
})
</script>

<style scoped>
.floor-plan-container {
  position: relative;
  width: 100%;
  height: 100%;
  min-height: 500px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
  border-radius: 16px;
  overflow: hidden;
}

/* 工具栏 */
.toolbar {
  position: absolute;
  top: 16px;
  left: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  z-index: 100;
  background: rgba(255, 255, 255, 0.95);
  padding: 8px 12px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
}

.toolbar-group {
  display: flex;
  gap: 4px;
}

.tool-btn {
  width: 36px;
  height: 36px;
  border: none;
  background: #f0f2f5;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  transition: all 0.2s ease;
}

.tool-btn:hover {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.toolbar-info {
  padding-left: 12px;
  border-left: 1px solid #e0e0e0;
}

.zoom-level {
  font-size: 12px;
  color: #888;
  font-weight: 500;
}

/* SVG 画布 */
.floor-plan-svg {
  display: block;
  width: 100%;
  height: 100%;
  cursor: grab;
}

.floor-plan-svg:active {
  cursor: grabbing;
}

/* D3 工具提示 */
.d3-tooltip {
  position: absolute;
  opacity: 0;
  pointer-events: none;
  z-index: 1000;
  background: linear-gradient(135deg, rgba(30, 30, 50, 0.98) 0%, rgba(20, 20, 35, 0.98) 100%);
  color: white;
  padding: 0;
  border-radius: 12px;
  font-size: 13px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.4);
  min-width: 180px;
  max-width: 250px;
  overflow: hidden;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: opacity 0.15s ease;
}

.d3-tooltip :deep(.tooltip-header) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 12px 16px;
  font-weight: 700;
  font-size: 15px;
}

.d3-tooltip :deep(.tooltip-body) {
  padding: 12px 16px;
}

.d3-tooltip :deep(.tooltip-row) {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
  color: rgba(255, 255, 255, 0.7);
}

.d3-tooltip :deep(.tooltip-row strong) {
  color: white;
}

.d3-tooltip :deep(.tooltip-footer) {
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.05);
  font-size: 11px;
  color: rgba(255, 255, 255, 0.5);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

/* 图例 */
.legend {
  position: absolute;
  bottom: 20px;
  right: 20px;
  background: rgba(255, 255, 255, 0.95);
  padding: 16px 20px;
  border-radius: 14px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
  backdrop-filter: blur(10px);
  z-index: 100;
}

.legend-title {
  font-weight: 700;
  font-size: 14px;
  color: #333;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-items {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-color {
  width: 20px;
  height: 20px;
  border-radius: 6px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.legend-label {
  font-size: 12px;
  color: #555;
  font-weight: 500;
}

/* 统计面板 */
.stats-panel {
  position: absolute;
  top: 16px;
  right: 20px;
  display: flex;
  gap: 16px;
  z-index: 100;
}

.stat-item {
  background: rgba(255, 255, 255, 0.95);
  padding: 12px 20px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  text-align: center;
  backdrop-filter: blur(10px);
}

.stat-value {
  display: block;
  font-size: 24px;
  font-weight: 800;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.stat-label {
  font-size: 11px;
  color: #888;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}
</style>
