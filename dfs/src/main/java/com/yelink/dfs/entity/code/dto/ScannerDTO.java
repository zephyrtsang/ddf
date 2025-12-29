package com.yelink.dfs.entity.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 扫描批次后展示给前端的对象
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScannerDTO {
    /**
     * 生产流水码
     */
    @Schema(description = "单品码")
    private String productFlowCode;

    /**
     * 成品码
     */
    @Schema(description = "成品码")
    private String finishedProductCode;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    private String relationNumber;


    /**
     * 自动添加流水码
     */
    @Schema(description = "自动添加流水码")
    private Boolean autoAddCode;



    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型")
    private Integer type;
}
