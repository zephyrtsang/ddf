package com.yelink.dfscommon.dto.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;
import java.util.Set;

/**
 * @description: 查询条件
 * @author: shuang
 * @time: 2023/3/3
 */
@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TargetRecordDTO {


   private Set<String> codes;

   private List<String> targetNames;
}
