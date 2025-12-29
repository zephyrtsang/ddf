package com.yelink.dfs.open.v1.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceDTO {

    @Schema(description = "设备id")
    private Integer deviceId;
    @Schema(description = "设备编码(多个用,分割)")
    private String deviceCodes;
    @Schema(description = "设备编码")
    private String deviceCode;
    @Schema(description = "设备名称")
    private String deviceName;
    @Schema(description = "车间编码")
    private String gridCode;
    @Schema(description = "产线编码")
    private String lineCode;
    @Schema(description = "设备类型id")
    private List<Integer> deviceModelIds;
    @Schema(description = "设备类型id")
    private Integer workCenterId;
    @Schema(description = "当前页")
    private Integer current;
    @Schema(description = "每页显示条数")
    private Integer size;
    @Schema(description = "工位编码")
    private String facCode;
    @Schema(description = "工位id")
    private Integer fid;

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

}

