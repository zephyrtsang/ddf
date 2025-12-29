package com.yelink.dfs.open.v1.approve.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ApproveNodeFieldUpdateDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 节点的全路径编码，父级编码.子级编码
     */
    @Schema(description = "节点的全路径编码，父级编码.子级编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField("full_path_code")
    private String fullPathCode;

    /**
     * 模块编码
     */
    @Schema(description = "模块编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField("module_code")
    private String moduleCode;

    /**
     * 业务字段编码
     */
    @Schema(description = "业务字段编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField("field_code")
    private String fieldCode;

    /**
     * 业务字段名称
     */
    @Schema(description = "业务字段名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField("field_name")
    private String fieldName;

}
