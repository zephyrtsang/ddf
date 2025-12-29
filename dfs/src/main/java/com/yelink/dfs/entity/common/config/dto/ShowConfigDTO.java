package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 业务配置-列表配置
 *
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ShowConfigDTO implements Serializable {
    ///**
    // * {@link OperationObjectConstant}
    // * 单据类型,销售订单、生产订单
    // */
    //private String orderType;

    /**
     * 配置的全路径编码
     */
    private String fullPathCode;

    /**
     * 是否启用,1启用、0未启用
     */
    private Boolean enable;

    /**
     * 是否启用补单
     */
    private Boolean addReportEnable;

}
