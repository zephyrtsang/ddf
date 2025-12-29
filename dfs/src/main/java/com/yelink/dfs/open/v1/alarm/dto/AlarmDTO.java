package com.yelink.dfs.open.v1.alarm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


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
public class AlarmDTO {

    /**
     * 告警分类编码（逗号分隔）
     */
    @Schema(description = "告警分类编码（逗号分隔）")
    private String alarmClassifyCodes;
    /**
     * 车间编号
     */
    @Schema(description = "车间编号")
    private String gridCode;
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;
    /**
     * 每页显示条数
     */
    @Schema(description = "每页显示条数")
    private Integer size;
    /**
     * 告警编号ID
     */
    @Schema(description = "告警编号ID")
    private String alarmCodeId;
    /**
     * 处理状态
     */
    @Schema(description = "处理状态：0-未处理 1-处理中 2-已处理")
    private Integer dealState;
    /**
     * 制造单元id
     */
    @Schema(description = "制造单元id")
    private Integer lineId;
    /**
     * 工位id
     */
    @Schema(description = "工位id")
    private Integer fid;
    /**
     * 设备编码
     */
    @Schema(description = "设备编码")
    private String deviceCode;
    /**
     * 采集器编码
     */
    @Schema(description = "采集器编码")
    private String eui;

    @Schema(description = "告警扩展字段1")
    private String alarmExtendFieldOne;

    @Schema(description = "告警扩展字段2")
    private String alarmExtendFieldTwo;

    @Schema(description = "告警扩展字段3")
    private String alarmExtendFieldThree;

    @Schema(description = "告警相关信息查询器")
    private AlarmDetail detailMatcher;


    @Data
    @ToString
    public static class AlarmDetail {
        @Schema(description = "相关信息名称, 需要完全匹配")
        private String name;
        @Schema(description = "相关信息值关键字, 模糊搜索")
        private String key;
    }
}

