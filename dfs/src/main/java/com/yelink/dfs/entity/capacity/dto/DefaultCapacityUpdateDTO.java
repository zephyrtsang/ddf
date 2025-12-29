package com.yelink.dfs.entity.capacity.dto;

import com.yelink.dfs.entity.capacity.DefaultCapacityEntity;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 默认产能配置更新对象
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DefaultCapacityUpdateDTO {

    /**
     * 标准产能：工厂产能和每月产能
     */
    private List<DictEntity> defaultStandardCapacities;

    /**
     * 默认配置生效顺序
     */
    private DictEntity defaultCapacitiesValueLogic;

    /**
     * 基本生产单元默认产能列表
     */
    private List<DefaultCapacityEntity> defaultCapacityEntities;
}
