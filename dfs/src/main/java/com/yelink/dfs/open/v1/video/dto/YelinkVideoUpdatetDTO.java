package com.yelink.dfs.open.v1.video.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;


/**
 * @description: 视频设备新增实体类DTO
 * @author: Chensn
 * @time: 2022/11/29
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class YelinkVideoUpdatetDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @NotNull(message = "id不能为空")
    private Integer id;

    /**
     * 设备名称
     */
    @Schema(description = "设备名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "设备名称不能为空")
    private String deviceName;

    /**
     * 设备编号
     */
    @Schema(description = "设备编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "设备编号不能为空")
    private String deviceCode;

    /**
     * 安装位置
     */
    @Schema(description = "安装位置", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "安装位置不能为空")
    private String address;

    /**
     * 在线状态
     */
    @Schema(description = "在线状态")
    private Boolean online;


    /**
     * 快照访问地址
     */
    @Schema(description = "快照访问地址")
    private String imageUrl;

    /**
     * 设备心跳时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "设备心跳时间")
    private Date heartTime;

    /**
     * 是否支持回放
     */
    @Schema(description = "是否支持回放")
    private Boolean backPlay;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 添加时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "添加时间")
    private Date addTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "更新时间")
    private Date updateTime;


//    @Schema(description = "componentIds")
//    private List<Integer> componentIds;

}
