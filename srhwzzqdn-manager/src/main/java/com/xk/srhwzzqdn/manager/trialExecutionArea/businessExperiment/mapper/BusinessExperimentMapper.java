package com.xk.srhwzzqdn.manager.trialExecutionArea.businessExperiment.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface BusinessExperimentMapper {
    // 商业试验-理财试验-时间范围内收益亏损汇总统计（invoice_type：3理财收益/8理财亏损）
    Map<String, Object> statWealthExperiment(@Param("beginTime") String beginTime,
                                             @Param("endTime") String endTime,
                                             @Param("owner") String owner);

    // 商业试验-理财试验-时间范围内收益亏损趋势序列（跨度小于等于62天按日、否则按月）
    List<Map<String, Object>> statWealthTrend(@Param("beginTime") String beginTime,
                                              @Param("endTime") String endTime,
                                              @Param("owner") String owner);

    // 商业试验-理财试验-在持资产列表（基金/股票、状态非已清仓）
    List<Map<String, Object>> selectHoldingAssets(@Param("owner") String owner);

    // 商业试验-理财试验-已清仓资产分组统计（清仓盈亏=invest_amount求和）
    List<Map<String, Object>> statClearedAssets(@Param("owner") String owner);

    // 商业试验-app软件佣金试验-时间范围内佣金汇总统计
    Map<String, Object> statCommissionExperiment(@Param("beginTime") String beginTime,
                                                 @Param("endTime") String endTime,
                                                 @Param("owner") String owner);

    // 商业试验-app软件佣金试验-时间范围内佣金趋势序列（跨度小于等于62天按日、否则按月）
    List<Map<String, Object>> statCommissionTrend(@Param("beginTime") String beginTime,
                                                  @Param("endTime") String endTime,
                                                  @Param("owner") String owner);

    // 商业试验-app软件佣金试验-时间范围内app佣金提现排行（按invoice_action分组）
    List<Map<String, Object>> statCommissionAppRank(@Param("beginTime") String beginTime,
                                                    @Param("endTime") String endTime,
                                                    @Param("owner") String owner);

    // 商业试验-指定账单类型集合的最新记账时间
    Map<String, Object> selectLatestRecordTime(@Param("invoiceTypes") List<Integer> invoiceTypes,
                                                @Param("owner") String owner);
}