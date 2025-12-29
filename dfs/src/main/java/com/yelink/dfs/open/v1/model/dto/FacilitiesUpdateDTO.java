package com.yelink.dfs.open.v1.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FacilitiesUpdateDTO {

    /**
     * 工位id
     */
    @Schema(description = "工位id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "工位id不能为空")
    private Integer fid;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "工位名称不能为空")
    private String fname;

    /**
     * 生产线id
     */
    @Schema(description = "生产线id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "生产线id不能为空")
    private Integer productionLineId;

    /**
     * 工位地址
     */
    @Schema(description = "工位地址")
    private String place;

    /**
     * 工位图片
     */
    @Schema(description = "工位图片")
    private String img;

    /**
     * 管理人真实姓名
     */
    @Schema(description = "管理人真实姓名")
    private String magNickname;

    /**
     * 管理人账号
     */
    @Schema(description = "管理人账号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "管理人账号不能为空")
    private String magName;

    /**
     * 管理人手机号码
     */
    @Schema(description = "管理人手机号码")
    private String magPhone;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    private String remark;

    /**
     * 经纬度
     */
    @Schema(description = "经纬度")
    private Object location;

    /**
     * 工位类型id
     */
    @Schema(description = "工位类型id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "工位类型id不能为空")
    private Integer modelId;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 0-不参与产线计数
     * 1-采集器 * 1
     * 2-采集器 * 包装系数
     */
    @Schema(description = "0-不参与产线计数,1-采集器 * 1,2-采集器 * 包装系数")
    private Integer isCheck;

    /**
     * 是否作为主计数工位
     */
    @Schema(description = "是否作为主计数工位")
    private Boolean isMain;

    /**
     * 是否作为不合格检测设备
     */
    @Schema(description = "是否作为不合格检测设备")
    private Boolean isDefective;

    /**
     * 是否计算产线投入量
     */
    @Schema(description = "是否计算产线投入量")
    private Boolean isInput;

    /**
     * 模型code
     */
    @Schema(description = "模型code", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模型code不能为空")
    private String modelCode;

    /**
     * 并发，即同时创建同类型工位的数量
     */
    @Schema(description = "同时创建同类型工位的数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "单位ID不能为空")
    private Integer count;

    /**
     * 绑定的员工账号
     */
    @Schema(description = "绑定的员工账号")
    private List<String> employeeName;

    /**
     * 质检工位选择的质检方案，前提：isDefective为true
     */
    @Schema(description = "质检工位选择的质检方案，前提：isDefective为true")
    private Integer defectSchemeId;

    /**
     * 是否为维修工位
     */
    @Schema(description = "是否为维修工位")
    private Boolean isMaintain;

    /**
     * 维修工位选择的维修方案，前提：isMaintain为true
     */
    @Schema(description = "维修工位选择的维修方案，前提：isMaintain为true")
    private Integer maintainSchemeId;

}
