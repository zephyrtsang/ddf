package com.yelink.dfs.entity.pack.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.pack.PackageOrderEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author zhuang
 * @Date 2022/4/22 10:12
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BatchUpdatePackageOrderDTO {
    @NotEmpty
    private List<PackageOrderEntity> list;
    /**
     * 状态
     * 1-创建、2-生效、3-包装、4-挂起、5-完成、6-关闭、7-取消
     */
    @Schema(description = "状态 1-创建、2-生效、3-包装、4-挂起、5-完成、6-关闭、7-取消")
    @NotNull
    private Integer state;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    private Double planQuantity;

    /**
     * 计划开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "计划开始时间")
    private Date startDate;

    /**
     * 计划结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "计划结束时间")
    private Date endDate;

    /**
     * 根据中作中心类型选择，lineId, teamId，deviceId对应的值
     */
    @Schema(description = "生产基本单元id")
    private Integer productionBasicUnitId;

    /**
     * 生产基本单元名称
     */
    @Schema(description = "生产基本单元名称")
    private String productionBasicUnitName;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;

}
