package com.yelink.dfs.entity.common;

import com.yelink.dfs.entity.target.TargetModelTableRelatedEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TargetTableConfigVO {
    private TargetModelTableRelatedEntity tableRelate;
    private List<TableEntity> tableColumns;
    private List<TableIndexEntity> tableIndexes;
}
