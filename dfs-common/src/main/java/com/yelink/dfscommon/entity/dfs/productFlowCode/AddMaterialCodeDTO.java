package com.yelink.dfscommon.entity.dfs.productFlowCode;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 一般工位机提交实体
 * @Date 2021-04-07 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AddMaterialCodeDTO {

    /**
     * 物料code
     */
    @Schema(description = "物料code")
    private String materialCode;

    /**
     * 反向添加物料码所属物料
     */
    @Schema(description = "反向添加物料码所属物料")
    private String reverseAdditionMaterialCode;

    /**
     * 反向添加物料码所属物料名称
     */
    @Schema(description = "反向添加物料码所属物料名称")
    private String reverseAdditionMaterialName;

    public AddMaterialCodeDTO(String materialCode) {
        this.materialCode = materialCode;
    }
}

