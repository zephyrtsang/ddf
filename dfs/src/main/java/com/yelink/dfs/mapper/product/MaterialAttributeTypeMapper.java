package com.yelink.dfs.mapper.product;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfscommon.entity.dfs.MaterialAttributeTypeEntity;
import org.springframework.stereotype.Repository;

/**
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@Repository
public interface MaterialAttributeTypeMapper extends BaseMapper<MaterialAttributeTypeEntity> {

    /**
     * 更新子级的全路径分类编码
     *
     * @param oldParentFullCode
     * @param newParentFullCode
     */
    void updateSonFullCode(String oldParentFullCode, String newParentFullCode);

}
