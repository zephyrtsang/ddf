package com.yelink.dfs.open.v1.user.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2023/8/14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysPostInsertDTO {

    /**
     * 主键ID
     */
    @Schema(description = "主键ID")
    private Integer id;

    /**
     * 岗位编码
     */
    @Schema(description = "岗位编码")
    private String postCode;

    /**
     * 岗位名称
     */
    @Schema(description = "岗位名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "岗位名称不能为空")
    private String postName;

    /**
     * 岗位等级
     */
    @Schema(description = "岗位等级", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "岗位等级不能为空")
    private String postLevel;

    /**
     * 兼容等级
     */
    @Schema(description = "兼容等级")
    private String relateLevel;

    /**
     * 兼容等级名称
     */
    @Schema(description = "兼容等级名称")
    private String relateLevelName;

    /**
     * 岗位状态 enable，disable
     */
    @Schema(description = "岗位状态 enable，disable")
    private String status;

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


}
