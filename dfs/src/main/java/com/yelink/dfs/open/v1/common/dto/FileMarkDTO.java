package com.yelink.dfs.open.v1.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2023/11/14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FileMarkDTO {


    @Schema(description = "url", requiredMode = Schema.RequiredMode.REQUIRED)
    private String url;


}
