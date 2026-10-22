<template>
  <div class="tab-app-commission">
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
          <el-button type="primary" @click="fetchAllData"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 指标卡行 -->
    <el-row :gutter="20" class="summary-row">
      <el-col :span="6">
        <el-card shadow="hover" class="summary-card gold-border">
          <div class="summary-item">
            <div class="summary-icon gold-bg"><el-icon><Money /></el-icon></div>
            <div class="summary-info">
              <div class="summary-label">累计佣金</div>
              <div class="summary-value income">{{ formatAmount(indicatorData.累计佣金) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="summary-card">
          <div class="summary-item">
            <div class="summary-icon blue-bg"><el-icon><Tickets /></el-icon></div>
            <div class="summary-info">
              <div class="summary-label">总笔数</div>
              <div class="summary-value">{{ indicatorData.总笔数 || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="summary-card">
          <div class="summary-item">
            <div class="summary-icon cyan-bg"><el-icon><DataLine /></el-icon></div>
            <div class="summary-info">
              <div class="summary-label">平均每笔</div>
              <div class="summary-value">{{ formatAmount(indicatorData.平均每笔) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="summary-card">
          <div class="summary-item">
            <div class="summary-icon purple-bg"><el-icon><Cellphone /></el-icon></div>
            <div class="summary-info">
              <div class="summary-label">活跃app数</div>
              <div class="summary-value">{{ indicatorData.活跃app数 || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- app排行：条形图 + 排行表 -->
    <el-row :gutter="20" class="section-row">
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-title">app佣金排行TOP10</span>
            </div>
          </template>
          <div ref="appRankChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="table-card">
          <template #header>
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-title">app佣金排行明细</span>
            </div>
          </template>
          <el-table :data="appRankList" v-loading="detailLoading" style="width: 100%" height="320" border stripe size="small">
            <el-table-column label="排名" align="center" width="70">
              <template #default="scope">
                <span class="rank-badge" :class="'rank-' + (scope.$index + 1 <= 3 ? scope.$index + 1 : 'normal')">{{ scope.$index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="app名称" label="app名称" align="left" min-width="170" show-overflow-tooltip />
            <el-table-column prop="提现笔数" label="提现笔数" align="center" width="95" />
            <el-table-column prop="总金额" label="总金额(元)" align="center" width="115">
              <template #default="scope">
                <span class="amount-income">{{ formatAmount(scope.row.总金额) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="占比" align="center" min-width="150">
              <template #default="scope">
                <el-progress :percentage="Number(scope.row.占比 || 0)" :stroke-width="10" color="#E6A23C" />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 佣金趋势 -->
    <el-row :gutter="20" class="section-row">
      <el-col :span="24">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-title">佣金趋势</span>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 佣金明细 -->
    <el-row :gutter="20" class="section-row">
      <el-col :span="24">
        <el-card shadow="hover" class="table-card">
          <template #header>
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-title">佣金提现明细</span>
              <el-tag size="small" type="info" effect="plain">共 {{ transactionTotal }} 条</el-tag>
            </div>
          </template>
          <el-table :data="transactionList" v-loading="transactionLoading" style="width: 100%" height="330" border stripe size="small">
            <el-table-column prop="recordTime" label="记账时间" align="center" width="170" />
            <el-table-column prop="invoiceAction" label="app名称/提现行为" align="left" min-width="190" show-overflow-tooltip />
            <el-table-column prop="amount" label="金额(元)" align="center" width="115">
              <template #default="scope">
                <span class="amount-income">{{ formatAmount(scope.row.amount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="dataSource" label="数据来源" align="center" width="125">
              <template #default="scope">
                <el-tag :type="scope.row.dataSource === 1 ? 'info' : 'warning'" size="small">{{ scope.row.dataSource === 1 ? '手动记账' : scope.row.dataSource === 2 ? '生活记忆转换' : scope.row.dataSource === 3 ? '娱乐记忆转换' : '-' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" align="left" min-width="200" show-overflow-tooltip />
          </el-table>
          <div class="pagination-div">
            <el-pagination v-model:current-page="pageParams.page" v-model:page-size="pageParams.limit" :page-sizes="PAGE_SIZES" @size-change="fetchTransactionData" @current-change="fetchTransactionData" layout="total, sizes, prev, pager, next" :total="transactionTotal" background />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { dayjs } from 'element-plus'
import { Search, Refresh, Money, Tickets, DataLine, Cellphone } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { GetAppCommissionDetail } from '@/api/trialExecutionArea/businessExperiment'
import { GetAssetAccountingByConditionAndPage } from '@/api/assetControlArea/assetAccounting'

const PAGE_SIZES = [10, 20, 50, 100]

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
    fetchAllData()
  }
}

const resetQuery = () => {
  initDefaultDateRange()
  fetchAllData()
}

// ==================== 详情数据 ====================
const indicatorData = ref({})
const appRankList = ref([])
const detailLoading = ref(false)

const fetchDetailData = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) {
    ElMessage.warning('请选择时间范围')
    return
  }
  detailLoading.value = true
  try {
    const result = await GetAppCommissionDetail(dateRange.value[0], dateRange.value[1])
    if (result.code === 200) {
      indicatorData.value = result.data.指标 || {}
      appRankList.value = result.data.app排行 || []
      await nextTick()
      renderAppRankChart(appRankList.value)
      renderTrendChart(result.data.趋势序列 || [])
    } else {
      ElMessage.error(result.message || '查询失败')
    }
  } catch (error) {
    ElMessage.error('查询失败')
  } finally {
    detailLoading.value = false
  }
}

// ==================== 明细数据 ====================
const transactionList = ref([])
const transactionTotal = ref(0)
const transactionLoading = ref(false)
const pageParams = ref({ page: 1, limit: 10 })

const fetchTransactionData = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) {
    ElMessage.warning('请选择时间范围')
    return
  }
  transactionLoading.value = true
  try {
    const queryDto = {
      recordTimeStart: dateRange.value[0] + ' 00:00:00',
      recordTimeEnd: dateRange.value[1] + ' 23:59:59',
      invoiceType: [1]
    }
    const result = await GetAssetAccountingByConditionAndPage(pageParams.value.page, pageParams.value.limit, queryDto)
    if (result.code === 200) {
      const pageInfo = result.data.dataList || {}
      transactionList.value = pageInfo.list || []
      transactionTotal.value = pageInfo.total || 0
    } else {
      ElMessage.error(result.message || '查询失败')
    }
  } catch (error) {
    ElMessage.error('查询失败')
  } finally {
    transactionLoading.value = false
  }
}

const fetchAllData = () => {
  pageParams.value.page = 1
  fetchDetailData()
  fetchTransactionData()
}

// ==================== 图表 ====================
const appRankChartRef = ref(null)
const trendChartRef = ref(null)
let appRankChart = null
let trendChart = null

// app佣金排行横向条形图（TOP10，条形图从下往上需要倒序）
const renderAppRankChart = (appRank) => {
  if (!appRankChartRef.value) return
  if (!appRankChart) {
    appRankChart = echarts.init(appRankChartRef.value)
  }
  const top10 = appRank.slice(0, 10).reverse()
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '10%', bottom: '3%', top: '3%', containLabel: true },
    xAxis: { type: 'value', name: '金额(元)' },
    yAxis: { type: 'category', data: top10.map(item => item.app名称) },
    series: [{
      name: '总金额', type: 'bar', barMaxWidth: 16,
      data: top10.map(item => Number(item.总金额 || 0)),
      itemStyle: {
        borderRadius: [0, 4, 4, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#F3D19E' },
          { offset: 1, color: '#E6A23C' }
        ])
      },
      label: { show: true, position: 'right', formatter: '{c}', color: '#909399', fontSize: 11 }
    }]
  }
  appRankChart.setOption(option, true)
}

// 佣金趋势折线+面积图
const renderTrendChart = (trendList) => {
  if (!trendChartRef.value) return
  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', top: 20, containLabel: true },
    xAxis: { type: 'category', data: trendList.map(item => item.时间), boundaryGap: false, axisLabel: { rotate: trendList.length > 12 ? 40 : 0 } },
    yAxis: { type: 'value', name: '金额(元)' },
    series: [{
      name: '佣金', type: 'line', smooth: true, symbolSize: 5,
      data: trendList.map(item => Number(item.佣金 || 0)),
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(230, 162, 60, 0.35)' },
          { offset: 1, color: 'rgba(230, 162, 60, 0.05)' }
        ])
      },
      itemStyle: { color: '#E6A23C' },
      lineStyle: { color: '#E6A23C', width: 2.5 }
    }]
  }
  trendChart.setOption(option, true)
}

// 窗口缩放图表自适应
const handleResize = () => {
  appRankChart && appRankChart.resize()
  trendChart && trendChart.resize()
}

// ==================== 格式化 ====================
const formatAmount = (value) => {
  if (value == null) return '-'
  return Number(value).toFixed(2)
}

// ==================== 生命周期 ====================
onMounted(() => {
  initDefaultDateRange()
  fetchAllData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  appRankChart && appRankChart.dispose()
  trendChart && trendChart.dispose()
})
</script>

<style scoped lang="scss">
.tab-app-commission {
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

/* 指标卡行 */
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

  &.gold-border {
    border-top: 3px solid #E6A23C;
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

    &.gold-bg {
      background: linear-gradient(135deg, #F3D19E 0%, #E6A23C 100%);
    }

    &.blue-bg {
      background: linear-gradient(135deg, #79BBFF 0%, #409EFF 100%);
    }

    &.cyan-bg {
      background: linear-gradient(135deg, #79D4C4 0%, #2FA89A 100%);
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

/* 区块行 */
.section-row {
  margin-bottom: 18px;
}

/* 卡片标题：左侧色条装饰 */
.table-card,
.chart-card {
  border-radius: 8px;

  .card-header {
    display: flex;
    align-items: center;
    gap: 8px;

    .header-bar {
      width: 4px;
      height: 16px;
      border-radius: 2px;
      background: linear-gradient(180deg, #E6A23C 0%, #F3D19E 100%);
    }

    .header-title {
      font-size: 14px;
      font-weight: 600;
      color: #303133;
    }
  }
}

/* 表格金额着色 */
.amount-income {
  color: #F56C6C;
  font-weight: 600;
}

/* 排名徽章 */
.rank-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  font-size: 12px;
  font-weight: 700;
  color: #909399;
  background: #f0f2f5;

  &.rank-1 {
    background: linear-gradient(135deg, #F89898 0%, #F56C6C 100%);
    color: #ffffff;
  }

  &.rank-2 {
    background: linear-gradient(135deg, #F3D19E 0%, #E6A23C 100%);
    color: #ffffff;
  }

  &.rank-3 {
    background: linear-gradient(135deg, #B39DDB 0%, #7E57C2 100%);
    color: #ffffff;
  }
}

/* 图表 */
.chart-card {
  .chart-container {
    height: 320px;
  }
}

/* 分页 */
.pagination-div {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}
</style>