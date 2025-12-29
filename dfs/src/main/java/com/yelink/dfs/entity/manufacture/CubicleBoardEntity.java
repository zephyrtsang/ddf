package com.yelink.dfs.entity.manufacture;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CubicleBoardEntity {

    /**
     * 工位id
     */
    @Schema(description = "工位id")
    private Integer fid;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    private String name;
    /**
     * 工位状态
     */
    @Schema(description = "工位状态")
    private String state;
    /**
     * 作业人
     */
    @Schema(description = "作业人")
    private String operator;
    /**
     * 工号
     */
    @Schema(description = "工号")
    private String jobNumber;
    /**
     * 当天工作时长
     */
    @Schema(description = "当天工作时长")
    private String duration;
    /**
     * 当前连续工作时长
     */
    @Schema(description = "当前连续工作时长")
    private String currentDuration;
    /**
     * 当天停机时长
     */
    @Schema(description = "当天停机时长")
    private String stop;
    /**
     * 当天产品加工时长
     */
    @Schema(description = "当天产品加工时长")
    private String processingTime;
    /**
     * 当天产品平均加工时间
     */
    @Schema(description = "当天产品平均加工时间")
    private String averageProcessingTime;
    /**
     * 产品数量
     */
    @Schema(description = "产品数量")
    private Double count;
    /**
     * 时间利用率
     */
    @Schema(description = "时间利用率")
    private String timeEfficiency;
    /**
     * 性能利用率
     */
    @Schema(description = "性能利用率")
    private String performanceEfficiency;
    /**
     * 产品合格率
     */
    @Schema(description = "产品合格率")
    private String qualificationRate;
    /**
     * oee
     */
    @Schema(description = "oee")
    private String oee;
    /**
     * 暂停时长
     */
    @Schema(description = "暂停时长")
    private String pause;
}
