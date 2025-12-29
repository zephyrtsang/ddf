package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedureFileEntity;
import com.yelink.dfs.open.v1.craft.vo.ProcedureFileSelectDTO;
import com.yelink.dfs.open.v2.common.dto.AppendixDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftAppendixDTO;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
public interface ProcedureFileService extends IService<ProcedureFileEntity> {
    /**
     * 通过工艺id和工序id获取工序附件
     * @param craftProcedureId
     * @return
     */
    List<ProcedureFileEntity> getEntityByProcedureIdAndCraftId(Integer craftProcedureId);

    Page<ProcedureFileEntity> getList(ProcedureFileSelectDTO selectDTO);

    /**
     * 查询工艺工序附件列表
     * @param dto
     * @return
     */
    List<AppendixDTO> getList(CraftAppendixDTO dto);
}
