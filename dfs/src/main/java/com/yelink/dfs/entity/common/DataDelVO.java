package com.yelink.dfs.entity.common;

import com.yelink.dfscommon.dto.DataDelSchema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 删除表数据的入参
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DataDelVO {

    private List<DataDelSchema> lastDeletes;
  
    private List<DeleteRecordEntity> deleteRecords;
}
