package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 业务配置-采购订单配置
 *
 * @author 
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderMaterialListConfigDTO implements Serializable {

    /**
     * 是否启用
     */
    private Boolean enable;
    
    /**
     * 已启用的功能
     */
    private List<String> enabledFeatures;

}
