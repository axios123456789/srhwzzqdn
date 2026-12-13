package com.xk.srhwzzqdn.manager.memoryEngramArea.service.impl;

import com.xk.srhwzzqdn.manager.memoryEngramArea.mapper.MemoryEngramMapper;
import com.xk.srhwzzqdn.manager.memoryEngramArea.service.MemoryEngramService;
import com.xk.srhwzzqdn.model.vo.memoryEngramArea.CommunicateDimensionVo;
import com.xk.srhwzzqdn.model.vo.memoryEngramArea.EngramCountVo;
import com.xk.srhwzzqdn.model.vo.memoryEngramArea.EngramOverviewVo;
import com.xk.srhwzzqdn.model.vo.memoryEngramArea.EngramTrendVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author: xk
 * @description: 记忆铭纂区服务实现（只读聚合，不做任何写操作）
 */
@Service
public class MemoryEngramServiceImpl implements MemoryEngramService {

    @Autowired
    private MemoryEngramMapper memoryEngramMapper;

    @Override
    public EngramOverviewVo getEngramOverview() {
        EngramOverviewVo overviewVo = new EngramOverviewVo();
        overviewVo.setTypeStats(memoryEngramMapper.getEngramTypeStats());
        overviewVo.setLinkedRowMemoryCount(memoryEngramMapper.getLinkedRowMemoryCount());
        return overviewVo;
    }

    @Override
    public List<EngramTrendVo> getCommunicateTrend(String beginTime, String endTime) {
        return memoryEngramMapper.getCommunicateTrend(beginTime, endTime);
    }

    @Override
    public CommunicateDimensionVo getCommunicateDimension(String beginTime, String endTime) {
        CommunicateDimensionVo dimensionVo = new CommunicateDimensionVo();
        dimensionVo.setSummary(memoryEngramMapper.getCommunicateSummary(beginTime, endTime));
        dimensionVo.setCommunicatorTop(memoryEngramMapper.getCommunicatorTop(10, beginTime, endTime));
        dimensionVo.setTypeDist(memoryEngramMapper.getCommunicateTypeDist(beginTime, endTime));
        dimensionVo.setRelationDist(memoryEngramMapper.getCommunicateRelationDist(beginTime, endTime));
        dimensionVo.setWayDist(memoryEngramMapper.getCommunicateWayDist(beginTime, endTime));
        return dimensionVo;
    }
}
