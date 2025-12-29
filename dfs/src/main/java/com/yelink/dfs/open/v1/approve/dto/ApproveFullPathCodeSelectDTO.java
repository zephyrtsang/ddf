package com.yelink.dfs.open.v1.approve.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ApproveFullPathCodeSelectDTO implements Serializable {

    /**
     * 配置的全路径编码
     */
    @Schema(description = "配置的全路径编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fullPathCode;

}
