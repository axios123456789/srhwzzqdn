<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>
        <el-icon><Opportunity /></el-icon>
        商业试验开展
      </h1>
    </div>

    <!-- 标签页 -->
    <el-tabs v-model="activeTab" class="main-tabs">
      <el-tab-pane label="总览" name="overview">
        <TabOverview v-if="activeTab === 'overview'" @switch-tab="handleSwitchTab" />
      </el-tab-pane>
      <el-tab-pane label="理财" name="wealthManagement">
        <TabWealthManagement v-if="activeTab === 'wealthManagement'" />
      </el-tab-pane>
      <el-tab-pane label="app软件佣金" name="appCommission">
        <TabAppCommission v-if="activeTab === 'appCommission'" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Opportunity } from '@element-plus/icons-vue'
import TabOverview from './businessExperimentRunTabs/tabOverview.vue'
import TabWealthManagement from './businessExperimentRunTabs/tabWealthManagement.vue'
import TabAppCommission from './businessExperimentRunTabs/tabAppCommission.vue'

const activeTab = ref('overview')

// 总览卡片点击跳转对应试验标签页
const handleSwitchTab = (tabName) => {
  activeTab.value = tabName
}
</script>

<style scoped>
/* 页面容器 */
.page-container {
  position: relative;
  width: 100%;
  min-height: 100vh;
  margin: 0;
  padding: 0;
  overflow: auto;
}

.page-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: url('src/assets/memory/background.gif');
  background-size: cover;
  background-attachment: fixed;
  opacity: 0.5;
  z-index: 0;
}

.page-container > * {
  position: relative;
  z-index: 1;
}

/* 页面标题头部 */
.page-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px 30px;
  margin-bottom: 0;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.page-header h1 {
  margin: 0;
  font-family: 方正姚体, sans-serif;
  color: white;
  font-size: 24px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.page-header h1 .el-icon {
  font-size: 28px;
}

/* 标签页样式 */
.main-tabs {
  margin: 0 15px;
}

:deep(.main-tabs .el-tabs__header) {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 4px 4px 0 0;
  padding: 0 15px;
  margin-bottom: 0;
}

:deep(.main-tabs .el-tabs__item) {
  font-size: 15px;
  font-weight: 600;
  height: 44px;
  line-height: 44px;
}

:deep(.main-tabs .el-tabs__content) {
  padding: 0;
}
</style>
