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
public class ProductionInspectionItemSelectDTO extends CommSelectPageDTO {
    /**
     * 检查项目组名称
     */
    @Schema(description = "检查项目组名称")
    private String teamName;
    
    /**
     * 检查项目名称
     */
    @Schema(description = "检查项目名称")
    private String itemName;
    
    /**
     * 检查项目组名称
     */
    @Schema(description = "检查项目编码")
    private String itemCode;


    /**
     * 检查标准名称
     */
    @Schema(description = "检查标准名称")
    private String standardName;

    /**
     * 检查内容
     */
    @Schema(description = "检查内容")
    private String inspectionContents;
    
    /**
     * 检查知识库
     */
    @Schema(description = "检查知识库")
    private String knowledgeBase;
    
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
