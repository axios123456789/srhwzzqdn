package com.xk.srhwzzqdn.manager.trialExecutionArea.businessExperiment.service;

import java.util.Map;

/**
 * 商业试验开展
 */
public interface BusinessExperimentService {
    /**
     * 商业试验-总览-所有商业试验情况数据获取（时间范围内汇总指标+趋势序列）
     * @param beginTime
     * @param endTime
     * @return
     */
    Map<String, Object> getExperimentOverview(String beginTime, String endTime);

    /**
     * 商业试验-理财试验-详情数据获取（范围内指标+在持资产+清仓统计+趋势序列）
     * @param beginTime
     * @param endTime
     * @return
     */
    Map<String, Object> getWealthManagementDetail(String beginTime, String endTime);

    /**
     * 商业试验-app软件佣金试验-详情数据获取（范围内指标+app排行+趋势序列）
     * @param beginTime
     * @param endTime
     * @return
     */
    Map<String, Object> getAppCommissionDetail(String beginTime, String endTime);
}