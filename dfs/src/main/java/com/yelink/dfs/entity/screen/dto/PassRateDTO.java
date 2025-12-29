package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yejiarun
 * @date 2021/7/21 15:53
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PassRateDTO {

    /**
     * 直通率
     */
    private Double passRate;
    /**
     * 最终良率
     */
    private Double finalPassRate;


}
