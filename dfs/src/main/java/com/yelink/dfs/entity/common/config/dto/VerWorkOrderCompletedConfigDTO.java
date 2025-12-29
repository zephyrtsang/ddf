package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 业务配置-报工数量校验配置
 *
 * @author Chensn
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class VerWorkOrderCompletedConfigDTO implements Serializable {

    /**
     * 完成数等于计划数校验方式 -- 无-null 提示语-Tips 限制语-Limit
     */
    private String verEqualCompletedEnable;

    /**
     * 完成数等于计划数提示语
     */
    private String verEqualCompletedTips;

    /**
     * 完成数等于计划数限制语
     */
    private String verEqualCompletedLimit;

    /**
     * 完成数大于0的校验方式 -- 无-null 提示语-Tips 限制语-Limit
     */
    private String verGtZeroCompletedEnable;

    /**
     * 完成数大于0的提示语
     */
    private String verGtZeroCompletedTips;

    /**
     * 完成数大于0的限制语
     */
    private String verGtZeroCompletedLimit;

}
