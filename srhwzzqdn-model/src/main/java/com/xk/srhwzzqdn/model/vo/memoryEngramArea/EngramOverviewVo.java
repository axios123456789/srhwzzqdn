package com.xk.srhwzzqdn.model.vo.memoryEngramArea;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author: xk
 * @description: 记忆铭纂总览（6类记忆总量 + 联想转化）
 */
@Data
@Schema(description = "记忆铭纂总览")
public class EngramOverviewVo {

    @Schema(description = "各类记忆统计")
    private List<EngramTypeStatVo> typeStats;

    @Schema(description = "已联想衍生的原始记忆条数")
    private Integer linkedRowMemoryCount;
}
