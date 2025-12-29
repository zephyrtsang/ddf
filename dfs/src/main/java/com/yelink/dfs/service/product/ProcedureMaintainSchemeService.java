package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedureMaintainSchemeEntity;

import java.util.List;


/**
 * @author shenzm
 * @Date 2022-09-20 10:40
 */
public interface ProcedureMaintainSchemeService extends IService<ProcedureMaintainSchemeEntity> {
    /**
     * 根据工序id获取工序维修信息
     * @return
     */
    List<ProcedureMaintainSchemeEntity> getListById(Integer id);

    /**
     * 根据工序id获取唯一工序质检信息
     * @return
     */
    ProcedureMaintainSchemeEntity getOneById(Integer id);

    /**
     * 根据工序id删除对应工序维修信息
     *
     * @return
     */
    boolean deleteByProcedureId(Integer id);
    /**
     * 新增、修改、删除工序维修信息
     *
     * @return
     */
    boolean insertOrDelete(ProcedureMaintainSchemeEntity entity);
}
