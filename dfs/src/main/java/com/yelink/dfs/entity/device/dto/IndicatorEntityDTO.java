package com.yelink.dfs.entity.device.dto;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.List;

/**
 * @author Shawn
 * @description: 各项指标通用实体
 * @time 2021/5/26 12:09
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class IndicatorEntityDTO {

    /**
     * 记录id
     */
    private String id;

    /**
     * 设施id
     */
    private Integer deviceId;

    /**
     * 指标名
     */
    private String targetName;
    /**
     * 指标中文名
     */
    private String targetCname;

    /**
     * 指标值
     */
    private String dataVal;

    /**
     * 指标单位
     */
    private String unit;
    /**
     * 时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String time;

    /**
     * 批次号
     */
    private String batch;
    /**
     * 本次下发的具体数据
     */
    @TableField(exist = false)
    private List<JSONObject> setData;
    /**
     * 物料编号
     */
    private String materialCode;
    /**
     * 物料名称
     */
    private String materialName;
    /**
     * 指标字段名
     */
    private String fieldName;
    /**
     * 指标表名
     */
    private String tableName;

    /**
     * 最大值
     */
    private String maxValue;

    /**
     * 最小值
     */
    private String minValue;

}
