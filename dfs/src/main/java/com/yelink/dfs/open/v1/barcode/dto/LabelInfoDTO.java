package com.yelink.dfs.open.v1.barcode.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LabelInfoDTO {

    /**
     * 标签组成信息编码
     */
    @Schema(description = "标签组成信息编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String infoCode;

}
