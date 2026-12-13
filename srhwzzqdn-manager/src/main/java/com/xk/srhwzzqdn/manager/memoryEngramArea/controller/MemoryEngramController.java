package com.xk.srhwzzqdn.manager.memoryEngramArea.controller;

import com.xk.srhwzzqdn.manager.memoryEngramArea.service.MemoryEngramService;
import com.xk.srhwzzqdn.model.vo.common.Result;
import com.xk.srhwzzqdn.model.vo.common.ResultCodeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: xk
 * @description: 记忆铭纂区控制器（记忆接受区的只读可视化聚合）
 */
@RestController
@RequestMapping("/superBrain/memoryEngram")
public class MemoryEngramController {

    @Autowired
    private MemoryEngramService memoryEngramService;

    /**
     * 6类记忆总量总览（指标卡，供各类铭纂页复用）
     */
    @GetMapping("/engramOverview")
    public Result getEngramOverview() {
        return Result.build(memoryEngramService.getEngramOverview(), ResultCodeEnum.SUCCESS);
    }

    /**
     * 交际记忆按日趋势（时间段，缺数日期由前端补零）
     * @param beginTime 开始日期 yyyy-MM-dd
     * @param endTime 结束日期 yyyy-MM-dd（含当天）
     */
    @GetMapping("/engramTrend")
    public Result getCommunicateTrend(@RequestParam(value = "beginTime", required = false) String beginTime,
                                      @RequestParam(value = "endTime", required = false) String endTime) {
        return Result.build(memoryEngramService.getCommunicateTrend(beginTime, endTime), ResultCodeEnum.SUCCESS);
    }

    /**
     * 交际记忆维度统计（摘要指标/交际人TOP10/交际类型/关系/方式分布，时间段）
     * @param beginTime 开始日期 yyyy-MM-dd
     * @param endTime 结束日期 yyyy-MM-dd（含当天）
     */
    @GetMapping("/communicateDimension")
    public Result getCommunicateDimension(@RequestParam(value = "beginTime", required = false) String beginTime,
                                          @RequestParam(value = "endTime", required = false) String endTime) {
        return Result.build(memoryEngramService.getCommunicateDimension(beginTime, endTime), ResultCodeEnum.SUCCESS);
    }
}
