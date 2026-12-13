package com.xk.srhwzzqdn.model.vo.memoryEngramArea;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author: xk
 * @description: 记忆铭纂按日趋势
 */
@Data
@Schema(description = "记忆铭纂按日趋势")
public class EngramTrendVo {

    @Schema(description = "统计日期 yyyy-MM-dd")
    private String statDate;

    @Schema(description = "当日记忆条数")
    private Integer cnt;
}
