package com.yelink.dfscommon.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @date 2021/12/28 14:42
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScreenTargetModelVo {
    /**
     * 指标采集类型（manual-手动采集   auto-自动采集）
     */
    private String targetCollectionType;
    /**
     * 指标中文名
     */
    private String targetCnname;
    /**
     * 指标值
     */
    private String targetValue;
    /**
     * 频率单位
     */
    private String unit;
    /**
     * 阈值上限
     */
    private Double upperLimit;
    /**
     * 阈值下限
     */
    private Double lowerLimit;

    /**
     * 上报时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 指标id
     */
    private Integer targetModelId;

    /**
     * 指标名
     */
    private String targetName;


    /**
     * 数据类型：number, string, date
     * DEFAULT 'number'
     */
    private String dataType;

    /**
     * 小数位数
     *  DEFAULT '1'
     */
    private Integer dataDecimalPoint;
}
