package com.xk.srhwzzqdn.model.vo.memoryEngramArea;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author: xk
 * @description: 交际人排行（TOP N）
 */
@Data
@Schema(description = "交际人排行")
public class CommunicatorTopVo {

    @Schema(description = "交际人名称")
    private String communicator;

    @Schema(description = "交际条数")
    private Integer cnt;

    @Schema(description = "累计交际时长(小时)")
    private BigDecimal totalDuration;
}
