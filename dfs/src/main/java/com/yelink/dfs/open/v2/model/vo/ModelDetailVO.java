package com.yelink.dfs.open.v2.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Schema(description = "工厂模型详情返回数据")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelDetailVO {
    @Schema(description = "主键ID")
    private Integer id;

    @Schema(description = "模型类型")
    private String type;

    @Schema(description = "模型名称")
    private String name;

    @Schema(description = "模型编码")
    private String code;

    @Schema(description = "模型图片")
    private String modelImg;

    @Schema(description = "仿真图")
    private String simulationImg;

    @Schema(description = "序号")
    private Integer seq;

    @Schema(description = "父级ID")
    private Integer pid;

    @Schema(description = "批次号")
    private String batchNumber;

    @Schema(description = "理论工作效率")
    private Double theoryEfficiency;

    @Schema(description = "标准工时")
    private Integer workingHours;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @Schema(description = "备注信息")
    private String remark;
}