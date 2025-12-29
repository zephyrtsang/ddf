package com.yelink.dfs.entity.pack.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @description 包装方案关联的数据对象
 * @Date 2021/4/23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PackageSchemeRelateDataDTO {

    /**
     * 状态
     */
    private Integer state;
    /**
     * 状态名称
     */
    private String stateName;
    /**
     * 单号
     */
    private String number;
    /**
     * 类型
     */
    private String type;

}
