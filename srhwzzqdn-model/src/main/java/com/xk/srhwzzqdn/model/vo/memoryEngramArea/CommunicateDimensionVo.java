package com.xk.srhwzzqdn.model.vo.memoryEngramArea;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author: xk
 * @description: 交际记忆铭纂维度统计
 */
@Data
@Schema(description = "交际记忆铭纂维度统计")
public class CommunicateDimensionVo {

    @Schema(description = "交际摘要指标（指标卡）")
    private CommunicateSummaryVo summary;

    @Schema(description = "交际人排行TOP N")
    private List<CommunicatorTopVo> communicatorTop;

    @Schema(description = "交际类型分布（code为t_communicate_memory_type字典code）")
    private List<EngramCountVo> typeDist;

    @Schema(description = "交际人关系分布（code为t_ty_people_relation字典code）")
    private List<EngramCountVo> relationDist;

    @Schema(description = "交际方式分布（code为t_communicate_way字典code）")
    private List<EngramCountVo> wayDist;
}
