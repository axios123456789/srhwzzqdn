<template>
  <div class="communicateMemoryEngramDT">
    <h1 style="margin-top: 10px; font-family: 方正姚体; color: black">
      &emsp;
      <el-icon><ChatDotRound /></el-icon>
      交际记忆铭纂
      <span class="engram-subtitle">—— 记忆接受区交际记忆的直观铭刻</span>
    </h1>

    <!--  时间范围筛选：快捷选择（日/月/年粒度）+ 自定义区间  -->
    <div class="filter-bar">
      <!--  注意：项目 element-plus 为 2.2.13，el-radio-button 仅支持 label 传值（value 属性 2.6.0 才支持）  -->
      <el-radio-group v-model="quickRange" size="small" @change="onQuickRangeChange">
        <el-radio-button label="7d">近7天</el-radio-button>
        <el-radio-button label="1m">近1个月</el-radio-button>
        <el-radio-button label="2m">近2个月</el-radio-button>
        <el-radio-button label="3m">近3个月</el-radio-button>
        <el-radio-button label="1y">近1年</el-radio-button>
        <el-radio-button label="all">全部</el-radio-button>
      </el-radio-group>
      <el-date-picker
          v-model="timeRange"
          type="daterange"
          size="small"
          range-separator="To"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          :clearable="false"
          :unlink-panels="true"
          style="width: 260px; margin-left: 12px"
          @change="onCustomRangeChange"
      />
    </div>

    <!--  指标卡：交际摘要（所选时间段内）  -->
    <el-row :gutter="12" class="stat-row">
      <el-col :span="4" v-for="card in summaryCards" :key="card.label">
        <div class="stat-card" :class="{ 'stat-card-active': card.highlight }">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value">{{ card.value }}</div>
          <div class="stat-sub">{{ card.sub }}</div>
        </div>
      </el-col>
    </el-row>

    <!--  图表区第一行：时间段趋势 + 交际人TOP10  -->
    <el-row :gutter="12" class="chart-row">
      <el-col :span="14">
        <div class="chart-card">
          <div class="chart-title">{{ trendTitle }}</div>
          <div ref="trendChartRef" class="chart-box"></div>
        </div>
      </el-col>
      <el-col :span="10">
        <div class="chart-card">
          <div class="chart-title">交际人排行 TOP10（所选时间段）</div>
          <div ref="topChartRef" class="chart-box"></div>
        </div>
      </el-col>
    </el-row>

    <!--  图表区第二行：交际类型 + 交际人关系 + 交际方式  -->
    <el-row :gutter="12" class="chart-row">
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">交际类型分布</div>
          <div ref="typeChartRef" class="chart-box"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">交际人关系分布</div>
          <div ref="relationChartRef" class="chart-box"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">交际方式分布</div>
          <div ref="wayChartRef" class="chart-box"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, ref } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { GetCommunicateEngramTrend, GetCommunicateEngramDimension } from '@/api/memoryEngramRegion/memoryEngram'
import { GetKeyAndValueByType } from '@/api/system/sysDict'

//====================数据字典====================
//交际类型
const communicateTypeItem = ref([])
//交际人关系
const communicatorRelationItem = ref([])
//交际方式
const communicateWayItem = ref([])

const loadDicts = async () => {
  const [typeRes, relationRes, wayRes] = await Promise.all([
    GetKeyAndValueByType('t_communicate_memory_type'),
    GetKeyAndValueByType('t_ty_people_relation'),
    GetKeyAndValueByType('t_communicate_way')
  ])
  communicateTypeItem.value = typeRes.data || []
  communicatorRelationItem.value = relationRes.data || []
  communicateWayItem.value = wayRes.data || []
}

//根据值和映射表获取中文文本（code=0 表示未填写）
const getDisplayText = (code, mappingArray) => {
  if (code === 0 || code === '0') return '未填写'
  const foundItem = mappingArray.find(item => item.value == code)
  return foundItem ? foundItem.text : String(code)
}

//====================时间范围筛选====================
//快捷选项与自定义区间（默认近2个月）
const quickRange = ref('2m')
const timeRange = ref([])

const fmtDate = d => {
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

//按快捷键计算区间（结束统一为今天，含当天）
const getRangeByQuick = key => {
  const now = new Date()
  const end = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  const start = new Date(end)
  if (key === '7d') start.setDate(start.getDate() - 6)
  else if (key === '1m') start.setMonth(start.getMonth() - 1)
  else if (key === '3m') start.setMonth(start.getMonth() - 3)
  else if (key === '1y') start.setFullYear(start.getFullYear() - 1)
  else if (key === 'all') start.setFullYear(2000, 0, 1)
  else start.setMonth(start.getMonth() - 2) // '2m' 及未知 key 兜底：近2个月
  return [fmtDate(start), fmtDate(end)]
}

//区间天数（含首尾）
const getDaysInRange = (start, end) => {
  const s = new Date(start.replace(/-/g, '/'))
  const e = new Date(end.replace(/-/g, '/'))
  return Math.floor((e - s) / 86400000) + 1
}

//快捷选择变化
const onQuickRangeChange = key => {
  timeRange.value = getRangeByQuick(key)
  fetchAllCharts()
}

//自定义区间变化（切换为自定义模式）
const onCustomRangeChange = val => {
  if (val && val.length === 2) {
    quickRange.value = ''
    fetchAllCharts()
  }
}

const fetchAllCharts = () => {
  fetchTrend()
  fetchTop()
}

//====================指标卡（所选时间段交际摘要）====================
const summaryCards = ref([])

const buildSummaryCards = (summary, communicatorTop, days) => {
  const top = (communicatorTop && communicatorTop.length > 0 && communicatorTop[0].communicator !== '未填写')
    ? communicatorTop[0]
    : null
  const cnt = summary.cnt || 0
  summaryCards.value = [
    { label: '交际记忆总量', value: cnt, sub: '条', highlight: true },
    { label: '累计交际时长', value: summary.totalDuration || 0, sub: '小时', highlight: false },
    { label: '平均单次时长', value: summary.avgDuration || 0, sub: '小时/次', highlight: false },
    { label: '交际人数量', value: summary.communicatorCount || 0, sub: '位（去重）', highlight: false },
    { label: '日均交际', value: days > 0 ? (cnt / days).toFixed(1) : 0, sub: '次/天', highlight: false },
    {
      label: '最常交际人',
      value: top ? top.communicator : '-',
      sub: top ? `共 ${top.cnt} 次 / ${top.totalDuration} 小时` : '该时段暂无数据',
      highlight: !!top
    }
  ]
}

//====================趋势图（按日/按月自适应粒度）====================
const trendChartRef = ref(null)
let trendChartInstance = null
const trendTitle = ref('交际记忆铭刻趋势')

//把后端返回的稀疏数据补齐到连续时间桶；超过92天自动切按月粒度
const buildBuckets = (start, end, rawList) => {
  const cntMap = {}
  rawList.forEach(item => { cntMap[item.statDate] = item.cnt })
  const s = new Date(start.replace(/-/g, '/'))
  const e = new Date(end.replace(/-/g, '/'))
  const days = getDaysInRange(start, end)
  const labels = []
  const values = []
  if (days > 92) {
    //按月聚合
    const cursor = new Date(s.getFullYear(), s.getMonth(), 1)
    const endMonth = new Date(e.getFullYear(), e.getMonth(), 1)
    while (cursor <= endMonth) {
      const key = `${cursor.getFullYear()}-${String(cursor.getMonth() + 1).padStart(2, '0')}`
      labels.push(key)
      let sum = 0
      rawList.forEach(item => {
        if (item.statDate.startsWith(key)) sum += item.cnt
      })
      values.push(sum)
      cursor.setMonth(cursor.getMonth() + 1)
    }
  } else {
    //按天补零
    const cursor = new Date(s)
    while (cursor <= e) {
      const key = fmtDate(cursor)
      labels.push(key.substring(5))
      values.push(cntMap[key] || 0)
      cursor.setDate(cursor.getDate() + 1)
    }
  }
  return { labels, values }
}

const fetchTrend = async () => {
  const [beginTime, endTime] = timeRange.value
  const { code, data, message } = await GetCommunicateEngramTrend(beginTime, endTime)
  if (code !== 200) {
    ElMessage.error(message || '获取交际趋势失败')
    return
  }
  const { labels, values } = buildBuckets(beginTime, endTime, data || [])
  trendChartInstance.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: {
      type: 'category',
      data: labels,
      axisLabel: { color: '#001528' }
    },
    yAxis: { type: 'value', minInterval: 1, axisLabel: { color: '#001528' } },
    series: [{
      name: '交际记忆条数',
      type: 'line',
      smooth: true,
      data: values,
      itemStyle: { color: '#02743B' },
      areaStyle: { color: 'rgba(2, 116, 59, 0.15)' }
    }]
  }, true)
}

//====================交际人TOP10====================
const topChartRef = ref(null)
let topChartInstance = null

const fetchTop = async () => {
  const [beginTime, endTime] = timeRange.value
  const { code, data, message } = await GetCommunicateEngramDimension(beginTime, endTime)
  if (code !== 200) {
    ElMessage.error(message || '获取交际维度统计失败')
    return
  }
  const days = getDaysInRange(beginTime, endTime)
  buildSummaryCards(data.summary || {}, data.communicatorTop || [], days)
  const topList = (data.communicatorTop || []).slice().reverse()
  topChartInstance.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: params => {
        const p = params[0]
        const top = (data.communicatorTop || [])[p.dataIndex]
        return `${p.name}<br/>交际 ${p.value} 次 / 累计 ${top ? top.totalDuration : 0} 小时`
      }
    },
    grid: { left: 90, right: 30, top: 10, bottom: 30 },
    xAxis: { type: 'value', minInterval: 1, axisLabel: { color: '#001528' } },
    yAxis: {
      type: 'category',
      data: topList.map(item => item.communicator),
      axisLabel: { color: '#001528' }
    },
    series: [{
      name: '交际次数',
      type: 'bar',
      data: topList.map(item => item.cnt),
      itemStyle: { color: '#02743B', borderRadius: [0, 6, 6, 0] },
      barMaxWidth: 18
    }]
  }, true)

  renderDistributionChart(typeChartInstance, data.typeDist, communicateTypeItem.value)
  renderDistributionChart(relationChartInstance, data.relationDist, communicatorRelationItem.value)
  renderDistributionChart(wayChartInstance, data.wayDist, communicateWayItem.value)
}

//====================三个分布饼图====================
const typeChartRef = ref(null)
const relationChartRef = ref(null)
const wayChartRef = ref(null)
let typeChartInstance = null
let relationChartInstance = null
let wayChartInstance = null

//铭纂区绿色系饼图配色
const engramPalette = ['#02743B', '#85FABF', '#0FDC78', '#80C1FF', '#0AB861', '#5CF5A8', '#B4FDD9', '#05994F', '#004D26', '#D3D4DA', '#52525B', '#EFAA17']

const renderDistributionChart = (chartInstance, distList, dictItems) => {
  const pieData = (distList || []).map(item => ({
    name: getDisplayText(item.code, dictItems),
    value: item.cnt
  }))
  chartInstance.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} 条 ({d}%)' },
    legend: { type: 'scroll', orient: 'horizontal', bottom: 0, textStyle: { color: '#001528', fontSize: 11 } },
    series: [{
      type: 'pie',
      radius: ['38%', '62%'],
      center: ['50%', '44%'],
      data: pieData,
      label: { color: '#001528', formatter: '{b}: {d}%' },
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 1 }
    }],
    color: engramPalette
  }, true)
}

//====================初始化与自适应====================
let resizeHandler = null

onMounted(async () => {
  trendChartInstance = echarts.init(trendChartRef.value)
  topChartInstance = echarts.init(topChartRef.value)
  typeChartInstance = echarts.init(typeChartRef.value)
  relationChartInstance = echarts.init(relationChartRef.value)
  wayChartInstance = echarts.init(wayChartRef.value)

  resizeHandler = () => {
    trendChartInstance && trendChartInstance.resize()
    topChartInstance && topChartInstance.resize()
    typeChartInstance && typeChartInstance.resize()
    relationChartInstance && relationChartInstance.resize()
    wayChartInstance && wayChartInstance.resize()
  }
  window.addEventListener('resize', resizeHandler)

  //默认近2个月
  timeRange.value = getRangeByQuick(quickRange.value)

  try {
    await loadDicts()
    await fetchTrend()
    await fetchTop()
  } catch (e) {
    console.error('交际记忆铭纽数据加载失败', e)
    ElMessage.error('交际记忆铭纂数据加载失败')
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeHandler)
  trendChartInstance && trendChartInstance.dispose()
  topChartInstance && topChartInstance.dispose()
  typeChartInstance && typeChartInstance.dispose()
  relationChartInstance && relationChartInstance.dispose()
  wayChartInstance && wayChartInstance.dispose()
})
</script>

<style scoped>
/**********************基本背景及页面布局样式*******************/
.communicateMemoryEngramDT {
  position: relative;
  width: 100%;
  min-height: 100vh;
  margin: 0;
  padding: 0 10px 20px 10px;
  overflow: auto;
}

.communicateMemoryEngramDT::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: url('src/assets/memory/green_img5.gif');
  background-size: cover;
  background-attachment: fixed;
  opacity: 0.5;
}

.communicateMemoryEngramDT > * {
  position: relative;
  z-index: 1;
}

.engram-subtitle {
  font-size: 14px;
  color: #52525b;
  font-weight: normal;
  font-family: "Microsoft YaHei", sans-serif;
}
/**********************************************************/

/* ****************** 时间筛选栏样式 ******************/
.filter-bar {
  margin-top: 10px;
  padding: 10px 14px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.4);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
}
/**********************************************************/

/* ****************** 指标卡样式 ******************/
.stat-row {
  margin-top: 12px;
}

.stat-card {
  background: rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.4);
  border-radius: 12px;
  padding: 12px 10px;
  text-align: center;
  transition: all 0.3s ease;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
}

.stat-card-active {
  border: 1.5px solid #02743B;
}

.stat-label {
  font-size: 12px;
  color: #52525b;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #02743B;
  margin: 4px 0;
  font-family: Inter, "Microsoft YaHei", sans-serif;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.stat-sub {
  font-size: 11px;
  color: #8c8c8c;
}
/**********************************************************/

/* ****************** 图表卡片样式 ******************/
.chart-row {
  margin-top: 12px;
}

.chart-card {
  background: rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.4);
  border-radius: 12px;
  padding: 14px 16px 6px 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: #001528;
  margin-bottom: 6px;
}

.chart-box {
  width: 100%;
  height: 300px;
}
/**********************************************************/
</style>
