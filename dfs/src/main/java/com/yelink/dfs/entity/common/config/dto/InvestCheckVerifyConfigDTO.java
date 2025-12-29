package com.yelink.dfs.entity.common.config.dto;

import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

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
public class InvestCheckVerifyConfigDTO extends FullPathCodeDTO implements Serializable {

    /**
     * 是否启用,1启用、0未启用
     */
    private Boolean enable;

    /**
     * 校验方式 -- 无-null 提示语-Tips 限制语-Limit
     */
    private String verWorkOrderInvestCheckEnable;

    /**
     * 提示语
     */
    private String verWorkOrderInvestCheckTips;

    /**
     * 限制语
     */
    private String verWorkOrderInvestCheckLimit;

    /**
     * 适用的工作中心
     */
    private List<Integer> enableWorkCenter;

}
