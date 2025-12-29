package com.yelink.dfs.entity.model.dto;

import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工作中心导入-中间转换
 *
 * @author idea
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ExcelParseWorkCenterDTO {

    private WorkCenterEntity workCenter;

//    private List<ProductionLineEntity> lines;
//    private List<Integer> basicDeviceIds;
//    private List<Integer> basicTeamIds;
//
//    private List<Integer> relevanceLineIds;
//    private List<Integer> relevanceDeviceIds;
//    private List<Integer> relevanceTeamIds;

}
