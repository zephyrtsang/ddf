package com.yelink.dfs.mapper.common.config;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfscommon.entity.dfs.FormFieldRuleConfigEntity;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-06-08 16:20
 */
@Repository
public interface FormFieldRuleConfigMapper extends BaseMapper<FormFieldRuleConfigEntity> {

    Page<FormFieldRuleConfigEntity> getList(String sql, Page<Object> page);

    /**
     * 批量添加物料基础字段规则配置
     * @param route 路由
     * @param fullPathCode 全路径编码
     * @param fieldNameFullPathCode 字段命名全路径编码
     */
    void batchAddMaterialBaseFieldRule(@Param("route") String route,
                                       @Param("fullPathCode") String fullPathCode,
                                       @Param("fieldNameFullPathCode") String fieldNameFullPathCode);

    /**
     * 查询指定路由下所有去重的fullPathCode和fieldNameFullPathCode组合
     * @param route 路由
     * @return 去重后的路径组合列表
     */
    List<FormFieldRuleConfigEntity> selectDistinctPathCodesByRoute(@Param("route") String route);

}
