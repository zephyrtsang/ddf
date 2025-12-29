package com.yelink.dfs.entity.common;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yelink.dfs.constant.model.VersionModelIdEnum;
import com.yelink.dfscommon.common.sort.BasePageDTO;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Optional;

/**
 * 版本变更记录
 *
 * @author idea*/
@Data
@ToString
@Builder
@EqualsAndHashCode(callSuper = true)
public class VersionChangeRecordSelectDTO extends BasePageDTO {


    /**
     * 模型类型枚举
     */
    private VersionModelIdEnum relateType;

    /**
     * 关联的id
     */
    private Integer relateId;

    private Boolean showAll;

    public Boolean getShowAll() {
        return Optional.ofNullable(showAll).orElse(false);
    }

    public LambdaQueryWrapper<VersionChangeRecordEntity> buildWrapper() {
        return  Wrappers.lambdaQuery(VersionChangeRecordEntity.class)
                .eq(VersionChangeRecordEntity::getRelateType, this.relateType)
                .eq(VersionChangeRecordEntity::getRelateId, this.relateId)
                .orderByDesc(VersionChangeRecordEntity::getId);
    }
}
