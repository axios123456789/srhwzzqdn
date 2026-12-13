import request from '@/utils/request'

const base_api = '/superBrain/memoryEngram' //记忆铭纂区基本路径

//6类记忆总量总览（指标卡）
export const GetEngramOverview = () => {
  return request({
    url: `${base_api}/engramOverview`,
    method: 'get',
  })
}

//交际记忆按日趋势（时间段 yyyy-MM-dd，含当天）
export const GetCommunicateEngramTrend = (beginTime, endTime) => {
  return request({
    url: `${base_api}/engramTrend`,
    method: 'get',
    params: { beginTime, endTime },
  })
}

//交际记忆维度统计（摘要指标/交际人TOP10/交际类型/关系/方式分布，时间段 yyyy-MM-dd）
export const GetCommunicateEngramDimension = (beginTime, endTime) => {
  return request({
    url: `${base_api}/communicateDimension`,
    method: 'get',
    params: { beginTime, endTime },
  })
}
