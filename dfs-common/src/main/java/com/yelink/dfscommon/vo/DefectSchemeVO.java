package com.yelink.dfscommon.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 质检方案
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DefectSchemeVO {

    @Schema(description = "主键")
    private Integer schemeId;

    @Schema(description = "方案名称")
    private String schemeName;

    @Schema(description = "质检方案类型,详见枚举查询列表")
    private String schemeType;

    @Schema(description = "质检方案关联类型,详见枚举查询列表")
    private String type;


    @Schema(description = "状态,详见枚举查询列表")
    private Integer status;


    @Schema(description = "备注")
    private String remark;

    @Schema(description = "质检方案类型名称")
    private String schemeTypeName;


    @Schema(description = "质检方案关联类型名称")
    private String typeName;


    @Schema(description = "状态名称")
    private String statusName;


    @Schema(description = "创建人")
    private String createBy;


    @Schema(description = "创建人名称")
    private String createByName;


    @Schema(description = "修改人")
    private String updateBy;


    @Schema(description = "修改人名称")
    private String updateByName;


    @Schema(description = "方案的不良定义列表")
    private List<DefectDefineVO> defineEntities;


    @Schema(description = "合格检查: 0-否 1-是")
    private Boolean qualifiedCheck;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

}
