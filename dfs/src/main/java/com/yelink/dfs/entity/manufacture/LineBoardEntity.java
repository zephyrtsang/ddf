package com.yelink.dfs.entity.manufacture;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LineBoardEntity {

    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    private String name;
    /**
     * 产线当前状态
     */
    @Schema(description = "产线当前状态")
    private String state;
    /**
     * 线长真实姓名
     */
    @Schema(description = "线长真实姓名")
    private String magNickname;

    /**
     * 线长电话
     */
    @Schema(description = "线长电话")
    private String magPhone;

    /**
     * 分时段产出量
     */
    @Schema(description = "分时段产出量")
    private List<OutputRecordEntity> outputRecord;
    /**
     * 设备运行时间
     */
    //private String duration;
    /**
     * 计划生产时间
     */
    //private String scheduleDuration;
    /**
     * 时间利用率
     */
    @Schema(description = "时间利用率")
    private float timeEfficiency;
    /**
     * 理论产品时间
     */
    //private String theoryProduceTime;
    /**
     * 产品数量
     */
    //private String productCount;
    /**
     * 性能利用率
     */
    @Schema(description = "性能利用率")
    private float performanceEfficiency;
    /**
     * 实际加工数
     */
    //private Integer handlingCount;
    /**
     * 产品合格数
     */
    //private Integer qualifiedCount;
    /**
     * 合格率
     */
    @Schema(description = "合格率")
    private float qualificationRate;
    /**
     * OEE
     */
    @Schema(description = "OEE")
    private float oee;

    /**
     * 小时产量最高记录
     */
    @Schema(description = "小时产量最高记录")
    private int recordMax;

    /**
     * 本月小时产量最高记录
     */
    @Schema(description = "本月小时产量最高记录")
    private int monthMax;

    /**
     * 本周小时产量最高记录
     */
    @Schema(description = "本周小时产量最高记录")
    private int weekMax;

    /**
     * 本月小时产量平均值
     */
    @Schema(description = "本月小时产量平均值")
    private double monthAvg;

    /**
     * 本周小时产量平均值
     */
    @Schema(description = "本周小时产量平均值")
    private double weekAvg;
}
