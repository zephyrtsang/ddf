package com.yelink.dfscommon.dto.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/4 20:51
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MaintainBatchDTO {
    /**
     * 工位id
     */
    private String workOrderNumber;
    /**
     * 工艺工序id
     */
    private Integer craftProcedureId;

    /**
     * 工位id
     */
    private Integer fid;


    private String userName;

    /**
     * 流水码列表
     */
    private List<String> flowCodeList;
}
