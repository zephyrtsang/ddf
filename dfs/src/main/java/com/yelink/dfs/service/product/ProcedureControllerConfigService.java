package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedureControllerConfigEntity;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-05-09 10:15
 */
public interface ProcedureControllerConfigService extends IService<ProcedureControllerConfigEntity> {

    /**
     * 获取工艺工序控制配置详情
     *
     * @param craftProcedureId
     * @return
     */
    ProcedureControllerConfigEntity getDetail(Integer craftProcedureId);

    /**
     * 修改工艺工序控制配置
     *
     * @param procedureControllerConfigEntity
     */
    void edit(ProcedureControllerConfigEntity procedureControllerConfigEntity);

    /**
     * 添加配置记录
     *
     * @return
     */
    ProcedureControllerConfigEntity saveConfig(Integer craftProcedureIdy);

    /**
     * 通过工艺工序id查询配置信息
     * @param craftProcedureId
     * @return
     */
    ProcedureControllerConfigEntity getEntityByCraftProcedureId(Integer craftProcedureId);

    /**
     * 通过工艺工序id列表查询配置信息
     * @param craftProcedureIds
     * @return
     */
    Map<Integer, ProcedureControllerConfigEntity> getMapByCraftProcedureIds(List<Integer> craftProcedureIds);
}
