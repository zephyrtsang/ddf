package com.yelink.dfs.entity.target.dto;

import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetTagEntity;
import lombok.Data;

import java.util.List;

/**
 * 指标批量更新
 * @author idea
 */
@Data
public class BatchUpdateTargetModelDTO {

    private List<TargetModelEntity> targetModels;

    /**
     * 单位
     */
    private String unit;

    private String dataType;

    /**
     * 小数位数
     * DEFAULT '1'
     */
    private Integer dataDecimalPoint;

    private List<TargetTagEntity> targetTags;
}
