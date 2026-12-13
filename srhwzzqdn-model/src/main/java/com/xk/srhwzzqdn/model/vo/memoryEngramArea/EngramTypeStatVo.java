package com.xk.srhwzzqdn.model.vo.memoryEngramArea;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author: xk
 * @description: 单类记忆铭纂统计（总量+总时长）
 */
@Data
@Schema(description = "单类记忆铭纂统计")
public class EngramTypeStatVo {

    @Schema(description = "记忆类型标识：row/work/life/fun/learn/communicate")
    private String memoryType;

    @Schema(description = "记忆条数")
    private Integer cnt;

    @Schema(description = "总时长(小时)")
    private BigDecimal totalDuration;
}
