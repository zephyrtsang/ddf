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
public class ListProcedureDTO {
    /**
     * 生产流水码
     */
    @Schema(description = "单品码")
    private String productFlowCode;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    private String relationNumber;


    /**
     * 工位id
     */
    @Schema(description = "工位id")
    private Integer fid;
}
