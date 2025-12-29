package com.yelink.dfs.mapper.product;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.MaterialRelateDataDTO;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * MaterialMapper
 *
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@Repository
public interface MaterialMapper extends BaseMapper<MaterialEntity> {
    /**
     * 获取关联物料的bom列表
     *
     * @param code 物料编号
     * @return List<MaterialRelateDataDTO>
     */
    List<MaterialRelateDataDTO> getRelateBomData(String code);

    /**
     * 获取关联物料的领料单列表
     *
     * @param code 物料编号
     * @return List<MaterialRelateDataDTO>
     */
    List<MaterialRelateDataDTO> getRelateTakeOutApplicationData(String code);

    /**
     * 获取关联物料的工单列表
     *
     * @param code 物料编号
     * @return List<MaterialRelateDataDTO>
     */
    List<MaterialRelateDataDTO> getRelateWorkOrderData(String code);

    /**
     * 获取启用的BOM个数
     *
     * @param code 物料编号
     * @return Integer
     */
    Integer getCountByProcessBomData(String code);

    /**
     * 获取过程中的领料单个数
     *
     * @param code 物料编号
     * @return Integer
     */
    Integer getCountByProcessTakeOutApplicationData(String code);

    Page<MaterialEntity> getList(String sql, Page<Object> page);
}
