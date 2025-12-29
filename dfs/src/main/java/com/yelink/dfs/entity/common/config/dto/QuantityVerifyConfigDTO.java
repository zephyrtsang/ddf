package com.yelink.dfs.entity.common.config.dto;

import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 数量校验配置
 *
 * @author sunwu
 * @Date 2022/9/20 16:32
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class QuantityVerifyConfigDTO extends FullPathCodeDTO implements Serializable {

    /**
     * 校验方式 -- 无-null 提示语-Tips 限制语-Limit
     */
    private String verCompletedEnable;

    /**
     * 提示语
     */
    private String verCompletedTips;

    /**
     * 限制语
     */
    private String verCompletedLimit;

}
