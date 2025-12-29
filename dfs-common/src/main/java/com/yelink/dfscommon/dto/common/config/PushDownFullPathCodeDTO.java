package com.yelink.dfscommon.dto.common.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 *
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PushDownFullPathCodeDTO implements Serializable {

    /**
     * 配置的全路径编码
     */
    @Schema(description = "配置的全路径编码")
    private String fullPathCode;

    /**
     * 当下推规则全关闭的情况下，是否隐藏下推单据类型，默认为隐藏
     */
    private Boolean isHideClosePushDownOrder = true;

}
