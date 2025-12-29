package com.yelink.dfs.entity.common.config.dto;

import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author sunwu
 * @Date 2022/9/20 16:32
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeConfigDTO extends FullPathCodeDTO implements Serializable {

    /**
     * 是否启用,1启用、0未启用
     */
    private Boolean enable;

    /**
     * 原单状态
     */
    private List<Integer> originalOrderStates;

    /**
     * 物料类型
     */
    private List<Integer> materialTypes;

    /**
     * 编码规则id
     */
    private Integer ruleId;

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
