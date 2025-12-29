package com.yelink.dfs.entity.maintain.dto;

import com.yelink.dfs.entity.feed.MaintainMaterialRecordEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintainDefineDTO {

    private Integer schemeId;
    private Integer maintainId;

    private Integer defectId;
    /**
     * 维修项目名称
     */
    private String maintainName;
    /**
     * 维修类型
     */
    private String maintainType;
    /**
     * 故障类型
     */
    private List<String> types;

    private List<Integer> fids;

    private List<String> urls;

    private String remark;

    /**
     * 质检材料说明列表
     */
    private List<MaintainMaterialRecordEntity> maintainMaterialRecordList;

}
