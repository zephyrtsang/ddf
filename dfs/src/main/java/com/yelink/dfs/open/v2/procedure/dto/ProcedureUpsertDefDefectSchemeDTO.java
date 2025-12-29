package com.yelink.dfs.open.v2.procedure.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工序定义质检
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureUpsertDefDefectSchemeDTO {



    /**
     * 关联质检表ID
     */
    @TableField(value = "scheme_id")
    @Schema(description = "关联质检表ID")
    private Integer schemeId;

    /**
     * 质检方案
     */
    @TableField(value = "scheme_name")
    @Schema(description = "质检方案")
    private String schemeName;



}
