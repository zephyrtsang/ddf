package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedureMaterialEntity;
import com.yelink.dfs.open.v1.craft.vo.ProcedureMaterialSelectDTO;


/**
 * 工序用料
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-05-25 21:18
 */
public interface ProcedureMaterialService extends IService<ProcedureMaterialEntity> {
    /**
     * 移除工艺绑定的物料信息
     *
     * @param craftId
     * @return
     */
    void removeByCraftId(Integer craftId);

    /**
     * 获取工艺工序物料列表
     *
     * @return
     */
    Page<ProcedureMaterialEntity> getList(ProcedureMaterialSelectDTO selectDTO);

    /**
     * 添加工序物料
     */
    void saveEntity(ProcedureMaterialEntity procedureMaterialEntity);

}
