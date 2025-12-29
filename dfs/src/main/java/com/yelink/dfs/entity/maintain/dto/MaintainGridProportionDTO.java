package com.yelink.dfs.entity.maintain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author shiqidi
 * @date 2022/10/19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintainGridProportionDTO {

    /**
     * 维修名称
     */
    private String maintainName;
    /**
     * 统计
     */
    private Integer count;

    private Boolean otherFlag = false;

}
