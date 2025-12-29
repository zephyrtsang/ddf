package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 业务配置-业务单元全局配置
 *
 * @author
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftRequiredConfDTO implements Serializable {

    /**
     * 工艺参数的参数值是否必填
     */
    private Boolean craftProcessParameterValueRequired;

}
