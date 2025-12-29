package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedureDeviceTypeEntity;
import com.yelink.dfs.open.v1.craft.vo.ProcedureDeviceSelectDTO;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-05-25 16:37
 */
public interface ProcedureDeviceTypeService extends IService<ProcedureDeviceTypeEntity> {

    /**
     * 获取工艺中所有设备类型的理论生产速度
     *
     * @param craftId
     * @return
     */
    Map<Integer, Double> getAllDeviceSpeedInCraft(Integer craftId);

    /**
     * 更新工艺路线-设备类型及对应的工序工时
     *
     * @param
     * @return
     */
    void updateEntityById(ProcedureDeviceTypeEntity deviceTypeEntity);

    /**
     * 删除工艺路线-设备类型
     *
     * @param
     * @return
     */
    void deleteEntityById(ProcedureDeviceTypeEntity entity);

    /**
     * 工序绑定设备
     *
     * @param deviceTypeEntity
     * @Author huangxiaocheng
     */
    Boolean addTargetReference(ProcedureDeviceTypeEntity deviceTypeEntity);

    /**
     * 获取工序id
     *
     * @param craftId
     * @param modelId
     * @return
     */
    ProcedureDeviceTypeEntity getProcedureId(Integer craftId, Integer modelId);

    /**
     * 获取工艺工序设备列表
     *
     * @return
     */
    Page<ProcedureDeviceTypeEntity> getList(ProcedureDeviceSelectDTO selectDTO);

    void addProcedureDeviceType(List<ProcedureDeviceTypeEntity> list);
}
