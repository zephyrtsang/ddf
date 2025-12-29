package com.yelink.dfscommon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScanCodeRuleSelectDTO {

    /**
     * 标识code
     */
    @Schema(description = "标识code")
    private String code;

    /**
     * 规则内容
     */
    @Schema(description = "规则内容")
    private String value;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;
    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 字段编码
     */
    @Schema(description = "字段编码")
    private String fieldCode;

    /**
     * 名称
     */
    @Schema(description = "名称")
    private String name;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private String states;

    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;

    /**
     * 每页显示条数
     */
    @Schema(description = "每页显示条数")
    private Integer size;

}
