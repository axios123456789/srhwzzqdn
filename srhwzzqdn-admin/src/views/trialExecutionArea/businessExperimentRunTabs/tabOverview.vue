<template>
  <div class="tab-overview">
    <!-- 时间范围筛选 -->
    <div class="filter-section">
      <el-form :inline="true" size="small">
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            :unlink-panels="true"
            :shortcuts="dateShortcuts"
            style="width: 320px"
            @change="handleDateChange"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 汇总指标条 -->
    <el-row :gutter="20" class="summary-row">
      <el-col :span="6">
        <el-card shadow="hover" class="summary-card">
          <div class="summary-item">
            <div class="summary-icon purple-bg"><el-icon><DataBoard /></el-icon></div>
            <div class="summary-info">
              <div class="summary-label">商业试验总数</div>
              <div class="summary-value">{{ summaryData.试验总数 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="summary-card income-border">
          <div class="summary-item">
            <div class="summary-icon income-bg"><el-icon><TrendCharts /></el-icon></div>
            <div class="summary-info">
              <div class="summary-label">总收益</div>
              <div class="summary-value income">{{ formatAmount(summaryData.总收益) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="summary-card loss-border">
          <div class="summary-item">
            <div class="summary-icon loss-bg"><el-icon><TrendCharts /></el-icon></div>
            <div class="summary-info">
              <div class="summary-label">总亏损</div>
              <div class="summary-value loss">{{ formatAmount(summaryData.总亏损) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="summary-card">
          <div class="summary-item">
            <div class="summary-icon blue-bg"><el-icon><Wallet /></el-icon></div>
            <div class="summary-info">
              <div class="summary-label">净收益</div>
              <div class="summary-value" :class="Number(summaryData.净收益) >= 0 ? 'income' : 'loss'">{{ formatAmount(summaryData.净收益) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 试验卡片 -->
    <el-row :gutter="20" class="card-row">
      <!-- 理财试验卡片 -->
      <el-col :span="12">
        <el-card shadow="hover" class="experiment-card" @click="switchToTab('wealthManagement')">
          <div class="experiment-header">
            <span class="experiment-name">理财</span>
            <el-tag type="success" size="small">进行中</el-tag>
          </div>
          <div class="experiment-main">
            <div class="profit-block">
              <div class="profit-label">净收益</div>
              <div class="profit-value" :class="Number(wealthData.净收益) >= 0 ? 'income' : 'loss'">
                {{ formatAmount(wealthData.净收益) }}
              </div>
            </div>
            <div class="mini-chart" ref="wealthSparkRef"></div>
          </div>
          <div class="experiment-metrics">
            <div class="metric">
              <span class="metric-label">收益笔数</span>
              <span class="metric-value">{{ wealthData.收益笔数 || 0 }}</span>
            </div>
            <div class="metric">
              <span class="metric-label">亏损笔数</span>
              <span class="metric-value">{{ wealthData.亏损笔数 || 0 }}</span>
            </div>
            <div class="metric">
              <span class="metric-label">累计收益</span>
              <span class="metric-value income">{{ formatAmount(wealthData.累计收益) }}</span>
            </div>
            <div class="metric">
              <span class="metric-label">累计亏损</span>
              <span class="metric-value loss">{{ formatAmount(wealthData.累计亏损) }}</span>
            </div>
          </div>
          <div class="experiment-footer">
            <span>最新记账：{{ formatDateTime(wealthData.最新记账时间) }}</span>
            <span class="enter-hint">查看详情 &gt;&gt;</span>
          </div>
        </el-card>
      </el-col>

      <!-- app软件佣金试验卡片 -->
      <el-col :span="12">
        <el-card shadow="hover" class="experiment-card" @click="switchToTab('appCommission')">
          <div class="experiment-header">
            <span class="experiment-name">app软件佣金</span>
            <el-tag type="success" size="small">进行中</el-tag>
          </div>
          <div class="experiment-main">
            <div class="profit-block">
              <div class="profit-label">累计佣金</div>
              <div class="profit-value income">{{ formatAmount(commissionData.累计佣金) }}</div>
            </div>
            <div class="mini-chart" ref="commissionSparkRef"></div>
          </div>
          <div class="experiment-metrics">
            <div class="metric">
              <span class="metric-label">总笔数</span>
              <span class="metric-value">{{ commissionData.总笔数 || 0 }}</span>
            </div>
            <div class="metric">
              <span class="metric-label">平均每笔</span>
              <span class="metric-value">{{ formatAmount(commissionData.平均每笔) }}</span>
            </div>
            <div class="metric">
              <span class="metric-label">活跃app数</span>
              <span class="metric-value">{{ commissionData.活跃app数 || 0 }}</span>
            </div>
            <div class="metric">
              <span class="metric-label">最优app</span>
              <span class="metric-value">{{ commissionData.最优app名称 || '-' }}</span>
            </div>
          </div>
          <div class="experiment-footer">
            <span>最新记账：{{ formatDateTime(commissionData.最新记账时间) }}</span>
            <span class="enter-hint">查看详情 &gt;&gt;</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header"><span class="header-bar"></span><span>收益趋势对比</span></div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header"><span class="header-bar"></span><span>盈亏对比</span></div>
          </template>
          <div ref="compareChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { dayjs } from 'element-plus'
import { Search, Refresh, DataBoard, TrendCharts, Wallet } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { GetExperimentOverview } from '@/api/trialExecutionArea/businessExperiment'

const emit = defineEmits(['switch-tab'])

// ==================== 时间范围 ====================
const dateRange = ref([])

// 时间快捷选项（近一周/近一月/近三月/近一年/当月/本年）
const dateShortcuts = [
  {
    text: '近一周',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 7)
      return [start, end]
    }
  },
  {
    text: '近一月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 30)
      return [start, end]
    }
  },
  {
    text: '近三月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 90)
      return [start, end]
    }
  },
  {
    text: '近一年',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 365)
      return [start, end]
    }
  },
  {
    text: '当月',
    value: () => {
      const end = new Date()
      const start = new Date(end.getFullYear(), end.getMonth(), 1)
      return [start, end]
    }
  },
  {
    text: '本年',
    value: () => {
      const end = new Date()
      const start = new Date(end.getFullYear(), 0, 1)
      return [start, end]
    }
  }
]

// 初始化默认近一月
const initDefaultDateRange = () => {
  const end = dayjs()
  const start = end.subtract(29, 'day')
  dateRange.value = [start.format('YYYY-MM-DD'), end.format('YYYY-MM-DD')]
}

const handleDateChange = () => {
  if (dateRange.value && dateRange.value.length === 2) {
    fetchData()
  }
}

const resetQuery = () => {
  initDefaultDateRange()
  fetchData()
}

// ==================== 数据 ====================
const summaryData = ref({})
const wealthData = ref({})
const commissionData = ref({})
const loading = ref(false)

const fetchData = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) {
    ElMessage.warning('请选择时间范围')
    return
  }
  loading.value = true
  try {
    const result = await GetExperimentOverview(dateRange.value[0], dateRange.value[1])
    if (result.code === 200) {
      summaryData.value = result.data.汇总 || {}
      wealthData.value = result.data.理财试验 || {}
      commissionData.value = result.data.佣金试验 || {}
      await nextTick()
      renderAllCharts()
    } else {
      ElMessage.error(result.message || '查询失败')
    }
  } catch (error) {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

// 跳转到对应试验标签页
const switchToTab = (tabName) => {
  emit('switch-tab', tabName)
}

// ==================== 图表 ====================
const trendChartRef = ref(null)
const compareChartRef = ref(null)
const wealthSparkRef = ref(null)
const commissionSparkRef = ref(null)

let trendChart = null
let compareChart = null
let wealthSpark = null
let commissionSpark = null

// 合并两试验趋势序列的时间轴（去重排序）
const mergeTrendTimeAxis = () => {
  const wealthTrend = wealthData.value.趋势序列 || []
  const commissionTrend = commissionData.value.趋势序列 || []
  const timeSet = new Set()
  wealthTrend.forEach(item => timeSet.add(item.时间))
  commissionTrend.forEach(item => timeSet.add(item.时间))
  return Array.from(timeSet).sort()
}

// 按合并时间轴对齐序列数值（缺失补null）
const alignTrendValues = (trendList, timeAxis, valueKey) => {
  const valueMap = {}
  trendList.forEach(item => {
    valueMap[item.时间] = Number(item[valueKey] || 0)
  })
  return timeAxis.map(time => (time in valueMap ? valueMap[time] : null))
}

const renderAllCharts = () => {
  renderTrendChart()
  renderCompareChart()
  renderWealthSpark()
  renderCommissionSpark()
}

// 收益趋势对比折线图
const renderTrendChart = () => {
  if (!trendChartRef.value) return
  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }
  const timeAxis = mergeTrendTimeAxis()
  const wealthTrend = wealthData.value.趋势序列 || []
  const commissionTrend = commissionData.value.趋势序列 || []

  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['理财收益', '理财亏损', 'app软件佣金'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: timeAxis, boundaryGap: false },
    yAxis: { type: 'value', name: '金额(元)' },
    series: [
      {
        name: '理财收益', type: 'line', smooth: true, data: alignTrendValues(wealthTrend, timeAxis, '收益'),
        itemStyle: { color: '#F56C6C' }
      },
      {
        name: '理财亏损', type: 'line', smooth: true, data: alignTrendValues(wealthTrend, timeAxis, '亏损'),
        itemStyle: { color: '#67C23A' }
      },
      {
        name: 'app软件佣金', type: 'line', smooth: true, data: alignTrendValues(commissionTrend, timeAxis, '佣金'),
        itemStyle: { color: '#409EFF' }
      }
    ]
  }
  trendChart.setOption(option, true)
}

// 盈亏对比柱状图（各试验收益/亏损/净额三柱并列）
const renderCompareChart = () => {
  if (!compareChartRef.value) return
  if (!compareChart) {
    compareChart = echarts.init(compareChartRef.value)
  }
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['收益', '亏损', '净额'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['理财', 'app软件佣金'] },
    yAxis: { type: 'value', name: '金额(元)' },
    series: [
      {
        name: '收益', type: 'bar', barGap: 0,
        data: [Number(wealthData.value.累计收益 || 0), Number(commissionData.value.累计佣金 || 0)],
        itemStyle: { color: '#F56C6C' }
      },
      {
        name: '亏损', type: 'bar',
        data: [Number(wealthData.value.累计亏损 || 0), 0],
        itemStyle: { color: '#67C23A' }
      },
      {
        name: '净额', type: 'bar',
        data: [Number(wealthData.value.净收益 || 0), Number(commissionData.value.累计佣金 || 0)],
        itemStyle: { color: '#409EFF' }
      }
    ]
  }
  compareChart.setOption(option, true)
}

// 理财迷你趋势图（净收益）
const renderWealthSpark = () => {
  if (!wealthSparkRef.value) return
  if (!wealthSpark) {
    wealthSpark = echarts.init(wealthSparkRef.value)
  }
  const trend = wealthData.value.趋势序列 || []
  const option = {
    grid: { left: 0, right: 0, top: 5, bottom: 0 },
    xAxis: { type: 'category', show: false, data: trend.map(item => item.时间) },
    yAxis: { type: 'value', show: false },
    series: [{
      type: 'line', smooth: true, symbol: 'none',
      data: trend.map(item => Number(item.净收益 || 0)),
      areaStyle: { opacity: 0.15 },
      lineStyle: { color: '#409EFF', width: 1.5 },
      itemStyle: { color: '#409EFF' }
    }]
  }
  wealthSpark.setOption(option, true)
}

// 佣金迷你趋势图（佣金）
const renderCommissionSpark = () => {
  if (!commissionSparkRef.value) return
  if (!commissionSpark) {
    commissionSpark = echarts.init(commissionSparkRef.value)
  }
  const trend = commissionData.value.趋势序列 || []
  const option = {
    grid: { left: 0, right: 0, top: 5, bottom: 0 },
    xAxis: { type: 'category', show: false, data: trend.map(item => item.时间) },
    yAxis: { type: 'value', show: false },
    series: [{
      type: 'line', smooth: true, symbol: 'none',
      data: trend.map(item => Number(item.佣金 || 0)),
      areaStyle: { opacity: 0.15 },
      lineStyle: { color: '#E6A23C', width: 1.5 },
      itemStyle: { color: '#E6A23C' }
    }]
  }
  commissionSpark.setOption(option, true)
}

// 窗口缩放图表自适应
const handleResize = () => {
  trendChart && trendChart.resize()
  compareChart && compareChart.resize()
  wealthSpark && wealthSpark.resize()
  commissionSpark && commissionSpark.resize()
}

// ==================== 格式化 ====================
const formatAmount = (value) => {
  if (value == null) return '-'
  return Number(value).toFixed(2)
}

const formatDateTime = (value) => {
  if (!value) return '-'
  return String(value).replace('T', ' ').substring(0, 19)
}

// ==================== 生命周期 ====================
onMounted(() => {
  initDefaultDateRange()
  fetchData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  trendChart && trendChart.dispose()
  compareChart && compareChart.dispose()
  wealthSpark && wealthSpark.dispose()
  commissionSpark && commissionSpark.dispose()
})
</script>

<style scoped lang="scss">
.tab-overview {
  padding: 15px;
}

/* 时间筛选区 */
.filter-section {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 6px;
  padding: 12px 15px 2px;
  margin-bottom: 18px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

/* 汇总指标条 */
.summary-row {
  margin-bottom: 18px;
}

.summary-card {
  border-radius: 8px;
  transition: transform 0.2s, box-shadow 0.2s;

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  }

  &.income-border {
    border-top: 3px solid #F56C6C;
  }

  &.loss-border {
    border-top: 3px solid #67C23A;
  }

  :deep(.el-card__body) {
    padding: 16px 18px;
  }
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 14px;

  .summary-icon {
    width: 46px;
    height: 46px;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;

    .el-icon {
      font-size: 22px;
      color: #ffffff;
    }

    &.income-bg {
      background: linear-gradient(135deg, #F89898 0%, #F56C6C 100%);
    }

    &.loss-bg {
      background: linear-gradient(135deg, #95D475 0%, #67C23A 100%);
    }

    &.blue-bg {
      background: linear-gradient(135deg, #79BBFF 0%, #409EFF 100%);
    }

    &.purple-bg {
      background: linear-gradient(135deg, #B39DDB 0%, #7E57C2 100%);
    }
  }

  .summary-info {
    flex: 1;
    min-width: 0;

    .summary-label {
      font-size: 13px;
      color: #909399;
      margin-bottom: 5px;
    }

    .summary-value {
      font-size: 23px;
      font-weight: 700;
      color: #303133;

      &.income {
        color: #F56C6C;
      }

      &.loss {
        color: #67C23A;
      }
    }
  }
}

/* 试验卡片 */
.card-row {
  margin-bottom: 18px;
}

.experiment-card {
  cursor: pointer;
  border-radius: 8px;
  transition: transform 0.2s, box-shadow 0.2s;

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.12);
  }

  :deep(.el-card__body) {
    padding: 18px 20px;
  }
}

.experiment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;

  .experiment-name {
    font-size: 16px;
    font-weight: 700;
    color: #303133;
  }
}

.experiment-main {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;

  .profit-block {
    .profit-label {
      font-size: 12px;
      color: #909399;
      margin-bottom: 4px;
    }

    .profit-value {
      font-size: 28px;
      font-weight: 700;

      &.income {
        color: #F56C6C;
      }

      &.loss {
        color: #67C23A;
      }
    }
  }

  .mini-chart {
    width: 260px;
    height: 60px;
  }
}

.experiment-metrics {
  display: flex;
  justify-content: space-between;
  background: #f5f7fa;
  border-radius: 4px;
  padding: 10px 15px;
  margin-bottom: 10px;

  .metric {
    display: flex;
    flex-direction: column;
    align-items: center;

    .metric-label {
      font-size: 12px;
      color: #909399;
      margin-bottom: 4px;
    }

    .metric-value {
      font-size: 14px;
      font-weight: 600;
      color: #303133;

      &.income {
        color: #F56C6C;
      }

      &.loss {
        color: #67C23A;
      }
    }
  }
}

.experiment-footer {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;

  .enter-hint {
    color: #409EFF;
  }
}

/* 图表区域 */
.charts-row {
  margin-bottom: 18px;
}

.chart-card {
  border-radius: 8px;

  .card-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    font-weight: 600;
    color: #303133;

    .header-bar {
      width: 4px;
      height: 16px;
      border-radius: 2px;
      background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
    }
  }

  .chart-container {
    height: 320px;
  }
}
</style>