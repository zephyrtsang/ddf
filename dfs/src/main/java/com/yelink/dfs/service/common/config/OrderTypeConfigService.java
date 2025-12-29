package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.dto.OrderTypeItemSelectDTO;
import com.yelink.dfscommon.dto.common.config.BusinessTypeListVO;
import com.yelink.dfscommon.dto.common.config.OrderTypeInfoVO;
import com.yelink.dfscommon.dto.common.config.OrderTypeFullPathCodeDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeItemAddDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeItemUpdateDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeSelectDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeTreeInsertDTO;
import com.yelink.dfscommon.entity.dfs.OrderTypeConfigEntity;
import com.yelink.dfscommon.entity.dfs.OrderTypeItemEntity;

import java.util.List;

/**
 * @author makejava
 * @since 2022-09-21 10:48:28
 */
public interface OrderTypeConfigService extends IService<OrderTypeConfigEntity> {

    List<OrderTypeConfigEntity> getTreeByFullPathCode(OrderTypeFullPathCodeDTO dto);

    Page<OrderTypeItemEntity> getPage(OrderTypeItemSelectDTO selectDTO);

    /**
     * 查询单据类型详情
     *
     * @param
     * @return
     */
    OrderTypeItemEntity getOrderTypeDetail(Integer id);

    void add(OrderTypeItemAddDTO addDTO);

    void update(OrderTypeItemUpdateDTO updateDTO);

    void addTreeNode(List<OrderTypeTreeInsertDTO> insertDTOs);
    /**
     * 在具体的业务类型下添加单据类型
     *
     * @param
     * @return
     */
    void batchAdd(List<OrderTypeItemAddDTO> insertDTOs);

    /**
     * 在具体的业务类型下更新单据类型
     *
     * @param
     * @return
     */
    void batchUpdate(List<OrderTypeItemUpdateDTO> updateDTOS);

    /**
     * 查询对应单据大类下的单据类型列表
     *
     * @param selectDTO 查询条件
     * @return
     */
    List<BusinessTypeListVO> getOrderTypeListByOrderCategory(OrderTypeSelectDTO selectDTO);

    /**
     * 查询对应业务类型下的单据类型列表
     *
     * @param selectDTO 查询条件
     * @return
     */
    List<BusinessTypeListVO> getOrderTypeListByBusinessType(OrderTypeSelectDTO selectDTO);

    /**
     * 根据单据大类编码获取默认单据类型
     *
     * @param categoryCode 单据大类编码
     * @return 单据类型编码
     */
    OrderTypeInfoVO getDefaultOrderTypeCodeByCategoryCode(String categoryCode);

    /**
     * 根据业务类型编码获取默认单据类型
     *
     * @param businessCode 业务类型编码
     * @return 单据类型编码
     */
    OrderTypeInfoVO getDefaultOrderTypeCodeByBusinessCode(String businessCode);

    /**
     * 根据单据大类编码、单据类型名称获取单据类型
     *
     * @param categoryCode 单据大类编码
     * @param orderTypeName 单据类型名称
     * @return 单据类型编码
     */
    OrderTypeInfoVO getOrderTypeByCategoryCodeAndOrderTypeName(String categoryCode, String orderTypeName);

    /**
     * 根据单据大类编码、单据类型编码获取业务类型
     *
     * @param categoryCode 单据大类编码
     * @param orderTypeCode 单据类型编码
     * @return 单据类型编码
     */
    OrderTypeInfoVO getBusinessTypeByCategoryCodeAndOrderTypeCode(String categoryCode, String orderTypeCode);

    /**
     * 查询对应单据大类下的单据类型列表（平铺单据类型）
     *
     * @param categoryCode 单据大类编码
     * @return
     */
    List<OrderTypeInfoVO> tileOrderTypeListByOrderCategory(String categoryCode);

    /**
     * 设置默认业务类型
     * @param code 编码
     */
    void setDefaultBusinessType(String code);
}

