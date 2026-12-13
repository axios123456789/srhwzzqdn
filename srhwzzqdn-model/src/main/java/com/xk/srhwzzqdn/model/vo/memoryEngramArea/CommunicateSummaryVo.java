package com.xk.srhwzzqdn.model.vo.memoryEngramArea;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author: xk
 * @description: 交际记忆摘要指标（交际铭纂页指标卡专用）
 */
@Data
@Schema(description = "交际记忆摘要指标")
public class CommunicateSummaryVo {

    @Schema(description = "交际记忆总量")
    private Integer cnt;

    @Schema(description = "累计交际时长(小时)")
    private BigDecimal totalDuration;

    @Schema(description = "平均单次时长(小时)")
    private BigDecimal avgDuration;

    @Schema(description = "交际人数量（去重，不含未填写）")
    private Integer communicatorCount;
}
