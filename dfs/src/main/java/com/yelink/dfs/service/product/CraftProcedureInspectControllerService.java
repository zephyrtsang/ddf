package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.CraftProcedureInspectControllerEntity;

import java.util.List;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-19 16:35
 */
public interface CraftProcedureInspectControllerService extends IService<CraftProcedureInspectControllerEntity> {

    /**
     * 工艺工序--获取检验控制配置详情
     *
     * @param craftProcedureId 工艺工序id
     * @return
     */
    List<CraftProcedureInspectControllerEntity> getCraftProcedureInspectControllerById(Integer craftProcedureId);

    /**
     * 工艺工序--新增默认配置
     * @param
     * @return
     */
    void saveConfig(Integer craftProcedureId);

    /**
     * 工艺工序--更新检验方案控制配置
     *
     * @param
     * @return
     */
    void updateCraftProcedureInspectController(List<CraftProcedureInspectControllerEntity> list);
}
