package com.yelink.dfs.entity.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description: 工作中心可选产线实体
 * @Author: zhuang
 * @Date: 2022/3/3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkCenterScheduleDTO {

    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    private Integer id;

    /**
     * 工作中心编码
     */
    @Schema(description = "工作中心编码")
    private String code;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String name;

    /**
     * 生产基本单元类型
     */
    @Schema(description = "生产基本单元类型")
    private String type;

    /**
     * 待排数
     */
    @Schema(description = "待排数")
    private Integer pendingNumber;

    /**
     * 已排数
     */
    @Schema(description = "已排数")
    private Integer alreadyNumber;

    /**
     * 上次导入时间
     */
    @Schema(description = "上次导入时间")
    private String lastImportTime;
}
