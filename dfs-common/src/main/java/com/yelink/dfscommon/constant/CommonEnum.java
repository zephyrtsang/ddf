package com.yelink.dfscommon.constant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 公共下拉选项实体
 * @author: zengfu
 * @create: 2020-07-02 14:21
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommonEnum {
    /**
     * 编号
     */
    @Schema(description = "编号")
    private Object code;
    /**
     * 名称
     */
    @Schema(description = "名称")
    private Object name;
    /**
     * 类型
     */
    @Schema(description = "类型")
    private Object type;
}
