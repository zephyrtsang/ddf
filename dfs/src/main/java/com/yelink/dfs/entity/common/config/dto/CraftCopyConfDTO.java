package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 业务配置-工艺复制配置
 *
 * @author Chensn
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftCopyConfDTO implements Serializable {

    /**
     * 是否启用
     */
    private Boolean enable;

    /**
     * 需要复制的模块
     */
    private List<String> needCopyModule;

}
