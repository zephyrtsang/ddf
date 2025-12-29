package com.yelink.dfs.entity.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 条码属性
 * @Date 2021-04-07 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeTargetDTO {
    /**
     * 条码号
     */
    @Schema(description = "条码号")
    private String code;

    /**
     * 属性英文名
     */
    @Schema(description = "属性英文名")
    private String targetEname;

    @Schema(description = "属性中文名")
    private String targetName;

    @Schema(description = "属性值")
    private String value;
    /**
     * 类型1-字符，2-文件，3-照片
     */
    @Schema(description = "类型1-字符，2-文件，3-照片")
    private Integer type;
    /**
     * 文件地址
     */
    @Schema(description = "文件地址")
    private String url;

    /**
     * 上报人
     */
    @Schema(description = "上报人")
    String reportBy;

    /**
     * 判定结果
     */
    @Schema(description = "判定结果")
    Boolean result;

}

