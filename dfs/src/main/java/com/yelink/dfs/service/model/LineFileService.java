package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.LineFileEntity;
import com.yelink.dfs.entity.product.dto.CraftFileDTO;

import java.util.List;

/**
 * @author yangyang
 * @Date 2022/1/6 16:29
 */
public interface LineFileService extends IService<LineFileEntity> {
    /**
     * 通过产线id查询产线附件关联表的数据
     *
     * @param productionLineId
     * @return
     */
    List<LineFileEntity> getEntityByProductionLineId(Integer productionLineId);

    /**
     * 通过产线id获取产线的附件(支持附件名称模糊查询)
     *
     * @param lineId
     * @param fileName
     * @return
     */
    List<CraftFileDTO> getLineFileByWorkNumber(Integer lineId, String fileName);
}
