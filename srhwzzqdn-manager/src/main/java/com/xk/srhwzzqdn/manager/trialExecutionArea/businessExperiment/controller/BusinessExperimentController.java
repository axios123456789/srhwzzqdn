package com.xk.srhwzzqdn.manager.trialExecutionArea.businessExperiment.controller;

import com.xk.srhwzzqdn.manager.trialExecutionArea.businessExperiment.service.BusinessExperimentService;
import com.xk.srhwzzqdn.model.vo.common.Result;
import com.xk.srhwzzqdn.model.vo.common.ResultCodeEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 商业试验开展
 */
@RestController
@RequestMapping("/superBrain/trialExecution/businessExperiment")
public class BusinessExperimentController {
    @Autowired
    private BusinessExperimentService businessExperimentService;

    private static final Logger logger = LoggerFactory.getLogger(BusinessExperimentController.class);

    /**
     * 商业试验-总览-所有商业试验情况数据获取（时间范围内汇总指标+趋势序列）
     * @param begin_time
     * @param end_time
     * @return
     */
    @GetMapping("/getExperimentOverview/{begin_time}/{end_time}")
    public Result getExperimentOverview(@PathVariable("begin_time") String begin_time,
                                        @PathVariable("end_time") String end_time){
        try {
            Map<String, Object> experimentOverview = businessExperimentService.getExperimentOverview(begin_time, end_time);
            return Result.build(experimentOverview, ResultCodeEnum.SUCCESS);
        } catch (Exception e) {
            //打印报错日志到控制台
            logger.error("获取商业试验总览数据失败", e);
            return Result.build(null, 500, "获取商业试验总览数据失败！");
        }
    }

    /**
     * 商业试验-理财试验-详情数据获取（范围内指标+在持资产+清仓统计+趋势序列）
     * @param begin_time
     * @param end_time
     * @return
     */
    @GetMapping("/getWealthManagementDetail/{begin_time}/{end_time}")
    public Result getWealthManagementDetail(@PathVariable("begin_time") String begin_time,
                                            @PathVariable("end_time") String end_time){
        try {
            Map<String, Object> wealthManagementDetail = businessExperimentService.getWealthManagementDetail(begin_time, end_time);
            return Result.build(wealthManagementDetail, ResultCodeEnum.SUCCESS);
        } catch (Exception e) {
            //打印报错日志到控制台
            logger.error("获取理财试验详情数据失败", e);
            return Result.build(null, 500, "获取理财试验详情数据失败！");
        }
    }

    /**
     * 商业试验-app软件佣金试验-详情数据获取（范围内指标+app排行+趋势序列）
     * @param begin_time
     * @param end_time
     * @return
     */
    @GetMapping("/getAppCommissionDetail/{begin_time}/{end_time}")
    public Result getAppCommissionDetail(@PathVariable("begin_time") String begin_time,
                                         @PathVariable("end_time") String end_time){
        try {
            Map<String, Object> appCommissionDetail = businessExperimentService.getAppCommissionDetail(begin_time, end_time);
            return Result.build(appCommissionDetail, ResultCodeEnum.SUCCESS);
        } catch (Exception e) {
            //打印报错日志到控制台
            logger.error("获取app软件佣金试验详情数据失败", e);
            return Result.build(null, 500, "获取app软件佣金试验详情数据失败！");
        }
    }
}