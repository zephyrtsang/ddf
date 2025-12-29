package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedurePostEntity;

import java.util.List;


/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
public interface ProcedurePostService extends IService<ProcedurePostEntity> {
    /**
     * 根据工序id获取工序人力信息
     * @return
     */
    List<ProcedurePostEntity> getListById(Integer id);

    /**
     * 根据工序id删除对应工序人力信息
     *
     * @return
     */
    boolean deleteByProcedureId(Integer id);

    boolean saveEntity(ProcedurePostEntity entity);

}
