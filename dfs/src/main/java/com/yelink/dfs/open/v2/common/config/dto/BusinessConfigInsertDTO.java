package com.yelink.dfs.open.v2.common.config.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.BusinessConfigValueEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 业务配置表
 *
 * @author zhenghengqiu
 * @Date 2023-04-17 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BusinessConfigInsertDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 配置编码
     */
    @Schema(description = "配置编码")
    private String code;

    /**
     * 配置名称
     */
    @Schema(description = "配置名称")
    private String name;

    /**
     * 配置的全路径编码，父级编码.子级编码
     */
    @Schema(description = "配置的全路径编码，父级编码.子级编码")
    private String fullPathCode;

    /**
     * 父级配置的全路径编码
     */
    @Schema(description = "父级配置的全路径编码")
    private String parentFullPathCode;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String description;

    /**
     * 服务名称
     */
    @Schema(description = "服务名称")
    private String serviceName;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 配置值列表
     */
    @Schema(description = "配置值列表")
    private List<BusinessConfigValueEntity> valueList;
}
