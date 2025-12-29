package com.yelink.dfscommon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zhenghengqiu
 * @Date 2022-07-07 14:55
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceReqDTO {

    /**
     * 指标参数
     */
    private String targetParams;
    /**
     * 工厂ID
     */
    private Integer aid;
    /**
     * 车间ID
     */
    private Integer gridId;
    /**
     * 产线ID
     */
    private Integer lineId;
    /**
     * 模型ID
     */
    private Integer modelId;
    /**
     * 设备ID
     */
    private Integer deviceId;
    /**
     * 设备ID列表
     */
    private List<Integer> deviceIds;
    /**
     * 当前页
     */
    private Integer current;
    /**
     * 每页显示条数
     */
    private Integer size;
    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startDate;
    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endDate;
    private String deviceCode;

}
