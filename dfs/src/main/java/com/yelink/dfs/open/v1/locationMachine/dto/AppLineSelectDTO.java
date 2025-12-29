package com.yelink.dfs.open.v1.locationMachine.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AppLineSelectDTO {

    /**
     * 小程序id
     */
    @Schema(description = "小程序id")
    @NotNull(message = "小程序id不能为空")
    private String appId;

    /**
     * 制造单元id
     */
    @Schema(description = "制造单元id")
    private String lineId;


    /**
     * 工单编号
     */
    @Schema(description = "工单编号")
    private String workOrderNumber;


    /**
     * 制造单元编号
     */
    @Schema(description = "制造单元编号")
    private String  productionLineCode;

    /**
     * 制造单元名称
     */
    @Schema(description = "制造单元名称")
    private String  name;

    /**
     * 车间名称
     */
    @Schema(description = "车间名称")
    public String gname;

    /**
     * 制造单元类型名称
     */
    @Schema(description = "制造单元类型")
    public String modelName;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String workCenterName;

    /**
     * 负责人真实姓名
     */
    @Schema(description = "负责人真实姓名")
    private String magNickname;

    /**
     * 负责人电话
     */
    @Schema(description = "负责人电话")
    private String magPhone;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String userName;

}
