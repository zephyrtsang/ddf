package com.yelink.dfs.open.v2.procedure.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工序定义维修
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureUpsertDefMaintainSchemeDTO {



    /**
     * 关联维修表ID
     */
    @TableField(value = "maintain_id")
    @Schema(description = "关联维修表ID")
    private Integer maintainId;

    /**
     * 维修方案
     */
    @TableField(value = "maintain_name")
    @Schema(description = "维修方案")
    private String maintainName;



}
