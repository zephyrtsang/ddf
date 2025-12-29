package com.yelink.dfs.entity.maintain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintainStatementPageDTO {


    /**
     * 完成数量
     */
    private Double finishCount;

    /**
     * 维修数量
     */
    private Integer maintainCount;

}
