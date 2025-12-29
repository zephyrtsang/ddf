package com.yelink.dfs.open.v1.defect.dto;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.defect.dto.FacDTO;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.maintain.MaintainSchemeEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;


/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintainSchemeDTO {


    @Schema(description = "主键")
    private Integer schemeId;


    @Schema(description = "维修方案名称")
    private String schemeName;


    @Schema(description = "维修方案类型, 详见枚举查询列表")
    private String schemeType;


    @Schema(description = "维修方案关联类型, 详见枚举查询列表")
    private String type;


    @Schema(description = "状态, 详见枚举查询列表")
    private Integer status;


    @Schema(description = "维修方案类型名称")
    private String schemeTypeName;


    @Schema(description = "维修方案关联类型名称")
    private String typeName;


    @Schema(description = "状态名称")
    private String statusName;


    @Schema(description = "备注")
    private String remark;


    @Schema(description = "创建人")
    private String createBy;


    @Schema(description = "修改人")
    private String updateBy;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "创建时间")
    private Date createTime;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "修改时间")
    private Date updateTime;


    @Schema(description = "维修定义列表")
    private List<MaintainDefineDTO> defineEntities;


    @Schema(description = "故障工位列表")
    private List<FacDTO> facDTOS;


    @Schema(description = "故障类型列表")
    private List<TypeEnumDTO> faultTypes;


    public static MaintainSchemeDTO convertToDto(MaintainSchemeEntity entity) {
        return JSONUtil.toBean(JSONUtil.toJsonStr(entity), MaintainSchemeDTO.class);
    }


}

