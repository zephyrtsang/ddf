package com.yelink.dfscommon.dto.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2023/6/21 10:24
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FeedRecordDTO {

    private String workOrderNumber;

    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 物料批次
     */
    private String materialBatch;
    /**
     * 上料时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date feedTime;

}
