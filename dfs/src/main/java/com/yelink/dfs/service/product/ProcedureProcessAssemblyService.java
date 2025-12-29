package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedureProcessAssemblyEntity;
import com.yelink.dfs.open.v1.craft.vo.ProcedureProcessAssemblySelectDTO;

import java.util.List;


/**
 * Service
 *
 * @author shenzm
 * @Date 2021-09-19
 */
public interface ProcedureProcessAssemblyService extends IService<ProcedureProcessAssemblyEntity> {

    /**
     * 根据工序id获取工序工装
     * @return
     */
    List<ProcedureProcessAssemblyEntity> getListById(Integer id);

    /**
     * 根据工序id删除对应工序工装信息
     *
     * @return
     */
    boolean deleteByProcedureId(Integer id);

    Boolean saveEntity(ProcedureProcessAssemblyEntity entity);

    /**
     * 获取工艺工序工装列表
     *
     * @return
     */
    Page<ProcedureProcessAssemblyEntity> getList(ProcedureProcessAssemblySelectDTO selectDTO);
}
