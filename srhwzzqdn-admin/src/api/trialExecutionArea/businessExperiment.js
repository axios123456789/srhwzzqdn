import request from "@/utils/request";

const base_api = '/superBrain/trialExecution/businessExperiment' //商业试验开展基本路径

// 获取商业试验总览数据（所有商业试验情况+汇总指标+趋势序列）
export const GetExperimentOverview = (beginTime, endTime) => {
  return request({
    url: `${base_api}/getExperimentOverview/${beginTime}/${endTime}`,
    method: 'get',
  })
}

// 获取理财试验详情数据（范围内指标+在持资产+清仓统计+趋势序列）
export const GetWealthManagementDetail = (beginTime, endTime) => {
  return request({
    url: `${base_api}/getWealthManagementDetail/${beginTime}/${endTime}`,
    method: 'get',
  })
}

// 获取app软件佣金试验详情数据（范围内指标+app排行+趋势序列）
export const GetAppCommissionDetail = (beginTime, endTime) => {
  return request({
    url: `${base_api}/getAppCommissionDetail/${beginTime}/${endTime}`,
    method: 'get',
  })
}