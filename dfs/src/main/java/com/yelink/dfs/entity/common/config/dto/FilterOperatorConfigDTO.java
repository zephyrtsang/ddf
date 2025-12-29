package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 业务配置-生产工单报工时根据产线过滤操作员配置
 *
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FilterOperatorConfigDTO implements Serializable {

    /**
     * 是否启用,1启用、0未启用
     */
    private Boolean enable;

    /**
     * 适用的制造单元
     */
    private List<Integer> enableLine;

}
