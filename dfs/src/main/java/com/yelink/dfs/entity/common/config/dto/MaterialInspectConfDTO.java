package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 业务配置-物料检验配置
 *
 * @author Chensn
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialInspectConfDTO implements Serializable {

    /**
     * 是否自动绑定来料检验配置
     */
    private Boolean isAutoBindIncomingInspect;

}
