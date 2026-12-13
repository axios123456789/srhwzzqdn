package com.xk.srhwzzqdn.model.vo.memoryEngramArea;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author: xk
 * @description: 维度分布计数（code为字典code，文本由前端字典映射）
 */
@Data
@Schema(description = "维度分布计数")
public class EngramCountVo {

    @Schema(description = "维度值（字典code或名称）")
    private String code;

    @Schema(description = "条数")
    private Integer cnt;
}
