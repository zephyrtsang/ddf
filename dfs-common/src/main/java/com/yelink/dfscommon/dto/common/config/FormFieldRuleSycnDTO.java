package com.yelink.dfscommon.dto.common.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 表单字段选项值同步dto
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FormFieldRuleSycnDTO implements Serializable {

    /**
     * 需要同步的节点路径
     */
    @Schema(description = "需要同步的节点路径")
    private String route;

    /**
     * 需要同步的字段编码
     */
    @Schema(description = "需要同步的字段编码")
    private String fieldCode;

    /**
     * 模块编码
     */
    @Schema(description = "模块编码")
    private String moduleCode;

    /**
     * 需要同步的内容
     */
    @Schema(description = "需要同步的内容")
    private FormFieldOptionDTO optionDTO;


}
