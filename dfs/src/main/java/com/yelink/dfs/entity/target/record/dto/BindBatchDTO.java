package com.yelink.dfs.entity.target.record.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author Chensn
 * @date 2022/5/25 19:40
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BindBatchDTO {

    /**
     * 是否全选绑定
     */
    private Boolean isChooseBindAll;

    /**
     * 工单号
     */
    private String relatedNumber;

    /**
     * 关联的批次
     */
    private String batch;
    /**
     * 流水码
     */
    private List<String> productFlowCodeList;
}
