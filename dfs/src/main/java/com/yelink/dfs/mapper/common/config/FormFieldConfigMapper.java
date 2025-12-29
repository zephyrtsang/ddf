package com.yelink.dfs.mapper.common.config;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.open.v1.common.dto.FormFieldInsertDTO;
import com.yelink.dfscommon.entity.dfs.FormFieldConfigEntity;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author zengzhengfu
 * @Date 2021-06-08 16:20
 */
@Repository
public interface FormFieldConfigMapper extends BaseMapper<FormFieldConfigEntity> {

    void addField(List<FormFieldInsertDTO> insertDTOS);

    /**
     * 批量添加物料基础字段
     * @param fullPathCode 全路径编码
     */
    void batchAddMaterialBaseField(@Param("fullPathCode") String fullPathCode);

}
