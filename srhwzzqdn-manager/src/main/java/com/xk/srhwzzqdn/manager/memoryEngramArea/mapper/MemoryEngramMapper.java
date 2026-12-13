package com.xk.srhwzzqdn.manager.memoryEngramArea.mapper;

import com.xk.srhwzzqdn.model.vo.memoryEngramArea.CommunicateSummaryVo;
import com.xk.srhwzzqdn.model.vo.memoryEngramArea.CommunicatorTopVo;
import com.xk.srhwzzqdn.model.vo.memoryEngramArea.EngramCountVo;
import com.xk.srhwzzqdn.model.vo.memoryEngramArea.EngramTrendVo;
import com.xk.srhwzzqdn.model.vo.memoryEngramArea.EngramTypeStatVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author: xk
 * @description: 记忆铭纂区聚合查询（只读，不涉及任何表结构变更）
 */
@Mapper
public interface MemoryEngramMapper {

    //6类记忆总量与总时长
    List<EngramTypeStatVo> getEngramTypeStats();

    //已联想衍生的原始记忆条数
    Integer getLinkedRowMemoryCount();

    //交际记忆按日趋势（时间段）
    List<EngramTrendVo> getCommunicateTrend(@Param("beginTime") String beginTime, @Param("endTime") String endTime);

    //交际人排行TOP N（时间段）
    List<CommunicatorTopVo> getCommunicatorTop(@Param("limit") Integer limit, @Param("beginTime") String beginTime, @Param("endTime") String endTime);

    //交际类型分布（多值FIND_IN_SET展开，时间段）
    List<EngramCountVo> getCommunicateTypeDist(@Param("beginTime") String beginTime, @Param("endTime") String endTime);

    //交际人关系分布（时间段）
    List<EngramCountVo> getCommunicateRelationDist(@Param("beginTime") String beginTime, @Param("endTime") String endTime);

    //交际方式分布（时间段）
    List<EngramCountVo> getCommunicateWayDist(@Param("beginTime") String beginTime, @Param("endTime") String endTime);

    //交际摘要指标（总量/时长/均次/交际人数，时间段）
    CommunicateSummaryVo getCommunicateSummary(@Param("beginTime") String beginTime, @Param("endTime") String endTime);
}
