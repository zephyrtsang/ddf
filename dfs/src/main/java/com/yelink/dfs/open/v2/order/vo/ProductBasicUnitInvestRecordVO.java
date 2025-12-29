package com.yelink.dfs.open.v2.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;


/**
 * @Description: 生产基本单元投产记录
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ProductBasicUnitInvestRecordVO {

    @Schema(description = "生产工单号")
    private String workOrderNumber;

    @Schema(description = "工作中心id")
    private Integer workCenterId;

    @Schema(description = "生产基本单元类型")
    private String productionBasicUnitType;

    @Schema(description = "生产基本单元id")
    private Integer productionBasicUnitId;

    @Schema(description = "生产基本单元名称")
    private String productionBasicUnitName;

    @Schema(description = "投产开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @Schema(description = "投产结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @Schema(description = "操作人")
    private String username;

}
