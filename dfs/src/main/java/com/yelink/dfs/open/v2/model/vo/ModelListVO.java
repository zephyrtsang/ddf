package com.yelink.dfs.open.v2.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 工厂模型类型列表VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ModelListVO {
    @Schema(description = "模型ID")
    private Integer id;

    @Schema(description = "模型名称")
    private String name;

    @Schema(description = "模型类型")
    private String type;

    @Schema(description = "模型编码")
    private String code;

    @Schema(description = "父级ID")
    private Integer pid;

    @Schema(description = "父级名称")
    private String pname;

    @Schema(description = "序号")
    private Integer seq;

    @Schema(description = "创建人名称")
    private String createByName;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @Schema(description = "是否有子节点")
    private Boolean hasChildren;
}