package com.yelink.dfscommon.dto.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2023/6/21 12:22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeAddFeedRecordDTO {
    /**
     * codeRecordIds, 这多个过站记录id 都关联相同的上料记录
     */
    private List<Integer> codeRecordIds;

    private Integer facId;

    private String workOrderNumber;

    /**
     * 创建人
     */
    private String createBy;
    /**
     * 上料记录物料
     */
    private List<FeedRecordDTO> feedRecords;
}
