<template>
  <div class="tab-wealth-management">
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
        <el-card shadow="hover" class="summary-card income-border">
          <div class="summary-item">
            <div class="summary-icon income-bg"><el-icon><TrendCharts /></el-icon></div>
            <div class="summary-info">
              <div class="summary-label">累计收益</div>
              <div class="summary-value income">{{ formatAmount(indicatorData.累计收益) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="summary-card loss-border">
          <div class="summary-item">
            <div class="summary-icon loss-bg"><el-icon><TrendCharts /></el-icon></div>
            <div class="summary-info">
              <div class="summary-label">累计亏损</div>
              <div class="summary-value loss">{{ formatAmount(indicatorData.累计亏损) }}</div>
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
              <div class="summary-value" :class="Number(indicatorData.净收益) >= 0 ? 'income' : 'loss'">{{ formatAmount(indicatorData.净收益) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="summary-card">
          <div class="summary-item">
            <div class="summary-icon purple-bg"><el-icon><Coin /></el-icon></div>
            <div class="summary-info">
              <div class="summary-label">在持投入</div>
              <div class="summary-value">{{ formatAmount(holdingInvestTotal) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 在持资产 + 清仓统计 -->
    <el-row :gutter="20" class="section-row">
      <el-col :span="16">
        <el-card shadow="hover" class="table-card">
          <template #header>
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-title">在持资产</span>
              <el-tag size="small" type="info" effect="plain">当前状态快照，不受时间范围影响</el-tag>
            </div>
          </template>
          <el-table :data="holdingAssets" v-loading="detailLoading" style="width: 100%" height="300" border stripe size="small">
            <el-table-column prop="资产名称" label="资产名称" align="left" min-width="220" show-overflow-tooltip />
            <el-table-column prop="资产类型" label="资产类型" align="center" width="90" />
            <el-table-column prop="投入金额" label="投入金额(元)" align="center" width="130">
              <template #default="scope">{{ formatAmount(scope.row.投入金额) }}</template>
            </el-table-column>
            <el-table-column prop="当前金额" label="当前金额(元)" align="center" width="130">
              <template #default="scope">{{ formatAmount(scope.row.当前金额) }}</template>
            </el-table-column>
            <el-table-column prop="盈亏额" label="盈亏额(元)" align="center" width="115">
              <template #default="scope">
                <span :class="Number(scope.row.盈亏额) > 0 ? 'amount-income' : Number(scope.row.盈亏额) < 0 ? 'amount-loss' : 'amount-normal'">{{ Number(scope.row.盈亏额) > 0 ? '+' : '' }}{{ formatAmount(scope.row.盈亏额) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="盈亏率" label="盈亏率" align="center" width="105">
              <template #default="scope">
                <span v-if="scope.row.盈亏率 != null" :class="Number(scope.row.盈亏率) > 0 ? 'amount-income' : Number(scope.row.盈亏率) < 0 ? 'amount-loss' : 'amount-normal'">{{ Number(scope.row.盈亏率) > 0 ? '+' : '' }}{{ Number(scope.row.盈亏率).toFixed(2) }}%</span>
                <span v-else class="amount-normal">-</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="table-card">
          <template #header>
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-title">清仓统计</span>
            </div>
          </template>
          <div class="cleared-list" v-loading="detailLoading">
            <div v-for="item in clearedStats" :key="item.资产类型" class="cleared-item">
              <div class="cleared-icon"><el-icon><Box /></el-icon></div>
              <div class="cleared-info">
                <div class="cleared-type">{{ item.资产类型 }}</div>
                <div class="cleared-count">清仓 {{ item.清仓数量 }} 笔</div>
              </div>
              <div class="cleared-amount" :class="Number(item.清仓盈亏) > 0 ? 'income' : Number(item.清仓盈亏) < 0 ? 'loss' : ''">
                {{ Number(item.清仓盈亏) > 0 ? '+' : '' }}{{ formatAmount(item.清仓盈亏) }}
              </div>
            </div>
            <el-empty v-if="clearedStats.length === 0 && !detailLoading" description="暂无清仓数据" :image-size="60" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 收益亏损趋势 -->
    <el-row :gutter="20" class="section-row">
      <el-col :span="24">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-title">收益/亏损趋势</span>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 收益亏损明细 -->
    <el-row :gutter="20" class="section-row">
      <el-col :span="24">
        <el-card shadow="hover" class="table-card">
          <template #header>
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-title">理财收益/亏损明细</span>
              <el-tag size="small" type="info" effect="plain">共 {{ transactionTotal }} 条</el-tag>
            </div>
          </template>
          <el-table :data="transactionList" v-loading="transactionLoading" style="width: 100%" height="330" border stripe size="small">
            <el-table-column prop="recordTime" label="记账时间" align="center" width="170" />
            <el-table-column prop="invoiceAction" label="账单行为" align="left" min-width="180" show-overflow-tooltip />
            <el-table-column prop="amount" label="金额(元)" align="center" width="120">
              <template #default="scope">
                <span :class="scope.row.transactionType === 1 ? 'amount-income' : 'amount-loss'">{{ formatAmount(scope.row.amount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="invoiceType" label="账单类型" align="center" width="110">
              <template #default="scope">
                <el-tag :type="scope.row.invoiceType === 3 ? 'danger' : 'success'" size="small">{{ getDisplayText(scope.row.invoiceType, invoiceTypeOptions) }}</el-tag>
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
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { dayjs } from 'element-plus'
import { Search, Refresh, TrendCharts, Wallet, Coin, Box } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { GetWealthManagementDetail } from '@/api/trialExecutionArea/businessExperiment'
import { GetAssetAccountingByConditionAndPage } from '@/api/assetControlArea/assetAccounting'
import { GetKeyAndValueByType } from '@/api/system/sysDict'
import { getDisplayText } from '@/utils/common'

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
const holdingAssets = ref([])
const clearedStats = ref([])
const detailLoading = ref(false)

// 在持投入合计
const holdingInvestTotal = computed(() => {
  return holdingAssets.value.reduce((sum, item) => sum + Number(item.投入金额 || 0), 0)
})

const fetchDetailData = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) {
    ElMessage.warning('请选择时间范围')
    return
  }
  detailLoading.value = true
  try {
    const result = await GetWealthManagementDetail(dateRange.value[0], dateRange.value[1])
    if (result.code === 200) {
      indicatorData.value = result.data.指标 || {}
      holdingAssets.value = result.data.在持资产 || []
      clearedStats.value = result.data.清仓统计 || []
      await nextTick()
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
const invoiceTypeOptions = ref([])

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
      invoiceType: [3, 8]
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

// 加载账单类型码值
const fetchDictOptions = async () => {
  try {
    const result = await GetKeyAndValueByType('invoice_type')
    if (result.code === 200) {
      invoiceTypeOptions.value = result.data || []
    }
  } catch (error) {
    ElMessage.error('获取码值失败')
  }
}

const fetchAllData = () => {
  pageParams.value.page = 1
  fetchDetailData()
  fetchTransactionData()
}

// ==================== 趋势图表 ====================
const trendChartRef = ref(null)
let trendChart = null

// 收益/亏损趋势柱状图
const renderTrendChart = (trendList) => {
  if (!trendChartRef.value) return
  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['收益', '亏损'], top: 5 },
    grid: { left: '3%', right: '4%', bottom: '3%', top: 40, containLabel: true },
    xAxis: { type: 'category', data: trendList.map(item => item.时间), axisLabel: { rotate: trendList.length > 12 ? 40 : 0 } },
    yAxis: { type: 'value', name: '金额(元)' },
    series: [
      {
        name: '收益', type: 'bar', barMaxWidth: 26,
        data: trendList.map(item => Number(item.收益 || 0)),
        itemStyle: { color: '#F56C6C', borderRadius: [3, 3, 0, 0] }
      },
      {
        name: '亏损', type: 'bar', barMaxWidth: 26,
        data: trendList.map(item => Number(item.亏损 || 0)),
        itemStyle: { color: '#67C23A', borderRadius: [3, 3, 0, 0] }
      }
    ]
  }
  trendChart.setOption(option, true)
}

// 窗口缩放图表自适应
const handleResize = () => {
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
  fetchDictOptions()
  fetchAllData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  trendChart && trendChart.dispose()
})
</script>

<style scoped lang="scss">
.tab-wealth-management {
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
      background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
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

.amount-loss {
  color: #67C23A;
  font-weight: 600;
}

.amount-normal {
  color: #909399;
}

/* 清仓统计 */
.cleared-list {
  padding: 8px 0;
  min-height: 260px;

  .cleared-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px 12px;
    border-bottom: 1px dashed #ebeef5;
    transition: background 0.2s;

    &:hover {
      background: #f5f7fa;
    }

    &:last-child {
      border-bottom: none;
    }

    .cleared-icon {
      width: 40px;
      height: 40px;
      border-radius: 8px;
      background: #ecf5ff;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;

      .el-icon {
        font-size: 18px;
        color: #409EFF;
      }
    }

    .cleared-info {
      flex: 1;
      min-width: 0;

      .cleared-type {
        font-size: 14px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 3px;
      }

      .cleared-count {
        font-size: 12px;
        color: #909399;
      }
    }

    .cleared-amount {
      font-size: 18px;
      font-weight: 700;

      &.income {
        color: #F56C6C;
      }

      &.loss {
        color: #67C23A;
      }
    }
  }
}

/* 图表 */
.chart-card {
  .chart-container {
    height: 300px;
  }
}

/* 分页 */
.pagination-div {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}
</style>