package com.yelink.dfscommon.dto.common.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 字段选项配置dto
 *
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FormFieldOptionDTO implements Serializable {

    /**
     * 唯一标识
     */
    private Integer id;

    /**
     * 选项类型(api--接口类型  table--枚举值 formula--公式)
     */
    private String type;

    /**
     * 输入框类型，单选，多选，输入框，文本框，json，文本
     * select，select-multiple，input，textarea，json，span
     */
    private String inputType;

    // 以下是类型为枚举值  需要传递的字段
    /**
     * 枚举列表
     */
    private List<EnumDTO> enums;

    // 以下是类型为接口  需要传递的字段

    private String relatedApiCode;

    // 以下是类型为公式  需要传递的字段
    /**
     * 取值公式
     */
    private String formula;

    /**
     * 子项类型
     */
    private String subType;

    // ------------------分割线-----------------------

    @Builder
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class EnumDTO {
        /**
         * 枚举值
         */
        private String value;
        /**
         * 枚举名称
         */
        private String label;
        /**
         * 备注
         */
        private String remark;
        /**
         * 显示顺序
         */
        private Integer showOrder;
        /**
         * 是否禁用
         */
        private Boolean isBan;

    }


}
