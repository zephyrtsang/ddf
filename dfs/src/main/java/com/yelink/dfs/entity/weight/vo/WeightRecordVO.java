package com.yelink.dfs.entity.weight.vo;

import com.yelink.dfs.entity.weight.WeightRecordEntity;
import com.yelink.dfscommon.utils.PageData;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author sunwu
 * @Date 2022/7/25 15:28
 */
@Data
@Builder
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class WeightRecordVO {
    /**
     * 总重量, 所有记录的
     */
    private Double totalWeightValue;

    /**
     * 本次分页查询的记录
     */
    private PageData<WeightRecordEntity> pageData;
}
