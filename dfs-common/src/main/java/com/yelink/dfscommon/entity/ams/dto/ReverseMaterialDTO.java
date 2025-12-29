package com.yelink.dfscommon.entity.ams.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 物料倒排类
 * @author: zhuang
 * @create:
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReverseMaterialDTO {

    /**
     * 列名
     */
    private String columnName;
    /**
     * 物料类型名称
     */
    private String materialTypeName;
    /**
     * 物料名称匹配规则
     */
    private String materialNameMatchRule;
    /**
     * 物料名称匹配值
     */
    private String materialNameMatchVal;
    /**
     * 物料规格匹配规则
     */
    private String materialStandardMatchRule;
    /**
     * 物料规格匹配值
     */
    private String materialStandardMatchVal;


}
