package com.xk.srhwzzqdn.manager.memoryEngramArea.service;

import com.xk.srhwzzqdn.model.vo.memoryEngramArea.CommunicateDimensionVo;
import com.xk.srhwzzqdn.model.vo.memoryEngramArea.EngramOverviewVo;
import com.xk.srhwzzqdn.model.vo.memoryEngramArea.EngramTrendVo;

import java.util.List;

/**
 * @author: xk
 * @description: 记忆铭纂区服务（只读聚合）
 */
public interface MemoryEngramService {

    //6类记忆总量总览
    EngramOverviewVo getEngramOverview();

    //交际记忆按日趋势（时间段，格式yyyy-MM-dd）
    List<EngramTrendVo> getCommunicateTrend(String beginTime, String endTime);

    //交际记忆维度统计（时间段，格式yyyy-MM-dd）
    CommunicateDimensionVo getCommunicateDimension(String beginTime, String endTime);
}
