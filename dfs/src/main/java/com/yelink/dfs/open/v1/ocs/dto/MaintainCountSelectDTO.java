package com.yelink.dfs.open.v1.ocs.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2023/11/7 17:05
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintainCountSelectDTO {
    /**
     * 产线
     */
    private String lineIds;
    /**
     * 工位id
     */
    private String fids;
    /**
     * 上报班组id
     */
    private String teamIds;
    /**
     * 维修项
     */
    private String maintainTypes;

}
