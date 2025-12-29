package com.yelink.dfs.entity.order.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2022/8/4 17:49
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ProductionInspectionPlanSelectDTO extends CommSelectPageDTO {
    /**
     * 检查方案编码
     */
    @Schema(description = "检查方案编码")
    private String planCode;
    
    /**
     * 检查方案名称
     */
    @Schema(description = "检查方案名称")
    private String planName;
    
    /**
     * 状态
     */
    @Schema(description = "状态")
    private String states;
    
    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;


}
