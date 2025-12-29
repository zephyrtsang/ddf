package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.AuxiliaryAttrSelectDTO;
import com.yelink.dfs.open.v2.material.dto.AuxiliaryAttrQueryDTO;
import com.yelink.dfscommon.common.service.ImportDataExtendService;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrEntity;


/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
public interface AuxiliaryAttrService extends IService<AuxiliaryAttrEntity>, ImportDataExtendService {

    /**
     * 查询特征参数列表
     *
     * @param selectDTO 查询条件
     * @return
     */
    Page<AuxiliaryAttrEntity> getList(AuxiliaryAttrSelectDTO selectDTO);

    /**
     * 新增特征参数及属性值
     *
     * @param
     * @return
     */
    void add(AuxiliaryAttrEntity entity);

    /**
     * 更新特征参数及属性值
     *
     * @param
     * @return
     */
    void update(AuxiliaryAttrEntity entity);

    /**
     * 删除特征参数
     *
     * @param
     * @return
     */
    void delete(String auxiliaryAttrCode);

    /**
     * 获取详情
     *
     * @param
     * @return
     */
    AuxiliaryAttrEntity detail(String auxiliaryAttrCode);

    /**
     * 新增生效的特征参数
     *
     * @param
     * @return
     */
    void addRelease(AuxiliaryAttrEntity entity);

    /**
     * 审批
     */
    void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username);

    /**
     * 批量审批
     *
     * @param dto
     */
    void approveBatch(ApproveBatchDTO dto);

    Page<AuxiliaryAttrEntity> getList2(AuxiliaryAttrQueryDTO dto);
}
