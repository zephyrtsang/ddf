package com.yelink.dfs.entity.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 设备列表查询入参
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceSelectDTO {

    /**
     * 设备编号
     */
    private List<Integer> ids;

    /**
     * 设备编号
     */
    private String deviceCode;
    /**
     * 设备编号(全名)
     */
    private String deviceFullCodes;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 设备类型名成
     */
    private String deviceTypeName;

    /**
     * 设备类型名称
     */
    private String deviceTypeNames;
    private String deviceTypeCodes;

    /**
     * 设备类型id
     */
    private String deviceModelId;

    /**
     * 设备类型id
     */
    private String deviceModelIds;

    /**
     * 设备编号
     */
    private String typeCode;

    /**
     * 设备名称
     */
    private String name;

    /**
     * 设备使用状态
     */
    private String useStates;

    /**
     * 品牌型号
     */
    private String brandModel;

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 工位ID
     */
    private String fid;
    private String facName;
    /**
     * 车间
     */
    private String gridIds;
    private String gname;

    /**
     * 数据源名称
     */
    private String templateSheetName;

    /**
     * 当前页
     */
    private Integer currentPage;

    /**
     * 当前页大小
     */
    private Integer pageSize;

    /**
     * 模型编码
     */
    private String modelCode;

    /**
     * 标签规则id
     */
    @Schema(description = "标签规则id")
    private Integer ruleId;

    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    private Object deviceExtendOne;
    /**
     * 扩展字段2
     */
    @Schema(description = "扩展字段2")
    private Object deviceExtendTwo;
    /**
     * 扩展字段3
     */
    @Schema(description = "扩展字段3")
    private Object deviceExtendThree;
    /**
     * 扩展字段4
     */
    @Schema(description = "扩展字段4")
    private Object deviceExtendFour;
    /**
     * 扩展字段5
     */
    @Schema(description = "扩展字段5")
    private Object deviceExtendFive;
    /**
     * 扩展字段6
     */
    @Schema(description = "扩展字段6")
    private Object deviceExtendSix;
    /**
     * 扩展字段7
     */
    @Schema(description = "扩展字段7")
    private Object deviceExtendSeven;
    /**
     * 扩展字段8
     */
    @Schema(description = "扩展字段8")
    private Object deviceExtendEight;
    /**
     * 扩展字段9
     */
    @Schema(description = "扩展字段9")
    private Object deviceExtendNine;
    /**
     * 扩展字段10
     */
    @Schema(description = "扩展字段10")
    private Object deviceExtendTen;

    /**
     * 不等于的条件
     * 设备备注
     */
    private String neRemark;

    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 班组类型名称(精准查询)
     */
    @Schema(description = "工作中心id")
    private Integer workCenterId;
}
