package com.yelink.dfs.open.v1.production.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CustomerMaterialListInsertDTO {


    /**
     * 状态(1-创建 2-生效 3-停用 4-废弃)
     */
    @Schema(description = "状态(1-创建 2-生效 3-停用 4-废弃)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "状态不能为空")
    private Integer state;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "物料编码不能为空")
    private String materialCode;

    /**
     * 客户物料编码
     */
    @Schema(description = "客户物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "客户物料编码不能为空")
    private String customerMaterialCode;

    /**
     * 客户物料名称
     */
    @Schema(description = "客户物料名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "客户物料名称不能为空")
    private String customerMaterialName;

    /**
     * 客户物料规格
     */
    @Schema(description = "客户物料规格")
    private String customerMaterialStandard;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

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
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateBy;


}
