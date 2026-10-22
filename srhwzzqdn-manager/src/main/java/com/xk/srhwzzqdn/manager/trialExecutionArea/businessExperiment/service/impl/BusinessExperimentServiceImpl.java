package com.xk.srhwzzqdn.manager.trialExecutionArea.businessExperiment.service.impl;

import com.xk.srhwzzqdn.manager.trialExecutionArea.businessExperiment.mapper.BusinessExperimentMapper;
import com.xk.srhwzzqdn.manager.trialExecutionArea.businessExperiment.service.BusinessExperimentService;
import com.xk.srhwzzqdn.util.AuthContextUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class BusinessExperimentServiceImpl implements BusinessExperimentService {
    @Autowired
    private BusinessExperimentMapper businessExperimentMapper;

    /**
     * 商业试验-总览-所有商业试验情况数据获取（时间范围内汇总指标+趋势序列）
     * @param beginTime
     * @param endTime
     * @return
     */
    @Override
    public Map<String, Object> getExperimentOverview(String beginTime, String endTime) {
        String owner = AuthContextUtil.get().getId();
        Map<String, Object> result = new java.util.HashMap<>();

        // 理财试验数据组装
        Map<String, Object> wealthExperiment = businessExperimentMapper.statWealthExperiment(beginTime, endTime, owner);
        BigDecimal wealthIncome = toBigDecimal(wealthExperiment != null ? wealthExperiment.get("累计收益") : null);
        BigDecimal wealthLoss = toBigDecimal(wealthExperiment != null ? wealthExperiment.get("累计亏损") : null);
        Map<String, Object> wealth = new java.util.HashMap<>();
        wealth.put("试验名称", "理财");
        wealth.put("试验编码", "wealthManagement");
        wealth.put("累计收益", wealthIncome);
        wealth.put("累计亏损", wealthLoss);
        wealth.put("净收益", wealthIncome.subtract(wealthLoss));
        wealth.put("收益笔数", toBigDecimal(wealthExperiment != null ? wealthExperiment.get("收益笔数") : null));
        wealth.put("亏损笔数", toBigDecimal(wealthExperiment != null ? wealthExperiment.get("亏损笔数") : null));
        wealth.put("最新记账时间", queryLatestRecordTime(Arrays.asList(3, 8), owner));
        wealth.put("趋势序列", businessExperimentMapper.statWealthTrend(beginTime, endTime, owner));

        // app软件佣金试验数据组装
        Map<String, Object> commissionExperiment = businessExperimentMapper.statCommissionExperiment(beginTime, endTime, owner);
        BigDecimal commissionAmount = toBigDecimal(commissionExperiment != null ? commissionExperiment.get("累计佣金") : null);
        Map<String, Object> commission = new java.util.HashMap<>();
        commission.put("试验名称", "app软件佣金");
        commission.put("试验编码", "appCommission");
        commission.put("累计佣金", commissionAmount);
        commission.put("总笔数", toBigDecimal(commissionExperiment != null ? commissionExperiment.get("总笔数") : null));
        commission.put("平均每笔", toBigDecimal(commissionExperiment != null ? commissionExperiment.get("平均每笔") : null).setScale(2, RoundingMode.HALF_UP));
        commission.put("活跃app数", toBigDecimal(commissionExperiment != null ? commissionExperiment.get("活跃app数") : null));
        commission.put("最新记账时间", queryLatestRecordTime(Arrays.asList(1), owner));

        // app佣金排行取第一名作为最优app
        List<Map<String, Object>> appRank = businessExperimentMapper.statCommissionAppRank(beginTime, endTime, owner);
        if (appRank != null && !appRank.isEmpty()) {
            Map<String, Object> topApp = appRank.get(0);
            commission.put("最优app名称", topApp.get("app名称"));
            commission.put("最优app金额", toBigDecimal(topApp.get("总金额")));
        } else {
            commission.put("最优app名称", "-");
            commission.put("最优app金额", BigDecimal.ZERO);
        }
        commission.put("趋势序列", businessExperimentMapper.statCommissionTrend(beginTime, endTime, owner));

        // 总览汇总：总收益=理财收益+佣金；总亏损=理财亏损；净收益=两者之差
        Map<String, Object> summary = new java.util.HashMap<>();
        BigDecimal totalIncome = wealthIncome.add(commissionAmount);
        summary.put("总收益", totalIncome);
        summary.put("总亏损", wealthLoss);
        summary.put("净收益", totalIncome.subtract(wealthLoss));
        summary.put("试验总数", 2);

        result.put("汇总", summary);
        result.put("理财试验", wealth);
        result.put("佣金试验", commission);
        return result;
    }

    /**
     * 商业试验-理财试验-详情数据获取（范围内指标+在持资产+清仓统计+趋势序列）
     * @param beginTime
     * @param endTime
     * @return
     */
    @Override
    public Map<String, Object> getWealthManagementDetail(String beginTime, String endTime) {
        String owner = AuthContextUtil.get().getId();
        Map<String, Object> result = new java.util.HashMap<>();

        // 范围内收益亏损指标
        Map<String, Object> stat = businessExperimentMapper.statWealthExperiment(beginTime, endTime, owner);
        BigDecimal income = toBigDecimal(stat != null ? stat.get("累计收益") : null);
        BigDecimal loss = toBigDecimal(stat != null ? stat.get("累计亏损") : null);
        Map<String, Object> indicator = new java.util.HashMap<>();
        indicator.put("累计收益", income);
        indicator.put("累计亏损", loss);
        indicator.put("净收益", income.subtract(loss));
        indicator.put("收益笔数", toBigDecimal(stat != null ? stat.get("收益笔数") : null));
        indicator.put("亏损笔数", toBigDecimal(stat != null ? stat.get("亏损笔数") : null));
        indicator.put("最新记账时间", queryLatestRecordTime(Arrays.asList(3, 8), owner));

        // 在持资产列表补充盈亏率（盈亏额÷投入金额，投入为0时为空）
        List<Map<String, Object>> holdingAssets = businessExperimentMapper.selectHoldingAssets(owner);
        if (holdingAssets != null) {
            for (Map<String, Object> asset : holdingAssets) {
                BigDecimal investAmount = toBigDecimal(asset.get("投入金额"));
                BigDecimal profitAmount = toBigDecimal(asset.get("盈亏额"));
                if (investAmount.compareTo(BigDecimal.ZERO) != 0) {
                    asset.put("盈亏率", profitAmount.multiply(new BigDecimal("100"))
                            .divide(investAmount, 2, RoundingMode.HALF_UP));
                } else {
                    asset.put("盈亏率", null);
                }
            }
        }

        result.put("指标", indicator);
        result.put("在持资产", holdingAssets);
        result.put("清仓统计", businessExperimentMapper.statClearedAssets(owner));
        result.put("趋势序列", businessExperimentMapper.statWealthTrend(beginTime, endTime, owner));
        return result;
    }

    /**
     * 商业试验-app软件佣金试验-详情数据获取（范围内指标+app排行+趋势序列）
     * @param beginTime
     * @param endTime
     * @return
     */
    @Override
    public Map<String, Object> getAppCommissionDetail(String beginTime, String endTime) {
        String owner = AuthContextUtil.get().getId();
        Map<String, Object> result = new java.util.HashMap<>();

        // 范围内佣金指标
        Map<String, Object> stat = businessExperimentMapper.statCommissionExperiment(beginTime, endTime, owner);
        Map<String, Object> indicator = new java.util.HashMap<>();
        indicator.put("累计佣金", toBigDecimal(stat != null ? stat.get("累计佣金") : null));
        indicator.put("总笔数", toBigDecimal(stat != null ? stat.get("总笔数") : null));
        indicator.put("平均每笔", toBigDecimal(stat != null ? stat.get("平均每笔") : null).setScale(2, RoundingMode.HALF_UP));
        indicator.put("活跃app数", toBigDecimal(stat != null ? stat.get("活跃app数") : null));
        indicator.put("最新记账时间", queryLatestRecordTime(Arrays.asList(1), owner));

        // app排行补充占比（app总金额÷范围内全部佣金）
        List<Map<String, Object>> appRank = businessExperimentMapper.statCommissionAppRank(beginTime, endTime, owner);
        BigDecimal totalCommission = toBigDecimal(stat != null ? stat.get("累计佣金") : null);
        if (appRank != null && totalCommission.compareTo(BigDecimal.ZERO) != 0) {
            for (Map<String, Object> app : appRank) {
                BigDecimal appAmount = toBigDecimal(app.get("总金额"));
                app.put("占比", appAmount.multiply(new BigDecimal("100"))
                        .divide(totalCommission, 2, RoundingMode.HALF_UP));
            }
        }

        result.put("指标", indicator);
        result.put("app排行", appRank);
        result.put("趋势序列", businessExperimentMapper.statCommissionTrend(beginTime, endTime, owner));
        return result;
    }

    /**
     * 查询指定账单类型集合的最新记账时间
     * @param invoiceTypes
     * @param owner
     * @return
     */
    private Object queryLatestRecordTime(List<Integer> invoiceTypes, String owner) {
        Map<String, Object> latest = businessExperimentMapper.selectLatestRecordTime(invoiceTypes, owner);
        return latest != null ? latest.get("最新记账时间") : null;
    }

    /**
     * 空安全BigDecimal转换
     * @param value
     * @return
     */
    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        return new BigDecimal(value.toString());
    }
}