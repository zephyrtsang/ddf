package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.TargetStatusFormulaEntity;
import com.yelink.dfscommon.constant.dfs.CompatorStateEnumDTO;

import java.util.List;

/**
 * @author yangyang
 * @Date 2022/1/21 12:22
 */
public interface TargetStatusFormulaService extends IService<TargetStatusFormulaEntity> {

    /**
     * 通过模型id删除指标状态公式与指标模型的关联表
     *
     * @param modelId
     */
    void removeByTargetId(Integer modelId);

    /**
     * 保存指标状态公式与指标模型的关联表
     *
     * @param targetStatusFormulaList
     */
    String saveTargetStatusFormulaEntity(List<TargetStatusFormulaEntity> targetStatusFormulaList);

    /**
     * 通过指标模型的状态以及模型id获取关联表
     *
     * @param statusCode
     * @param modelId
     * @return
     */
    List<TargetStatusFormulaEntity> getStatusFormulaEntityByIdAndStatus(int statusCode, Integer modelId);

    /**
     * 设置传入的值是否在该范围内
     */
    void setFlagInFormulaEntity(TargetStatusFormulaEntity targetStatusFormulaEntity, String dataVal);

    /**
     * 获取运算符下拉列表
     *
     * @return
     */
    List<CompatorStateEnumDTO> getFormulaComportorList();

    /**
     * 获取连接符号
     *
     * @return
     */
    List<CompatorStateEnumDTO> getTargetSymbolList();

    List<TargetStatusFormulaEntity> getStatusFormulaEntityList(List<TargetStatusFormulaEntity> targetStatusFormulaEntityList, int code);

    String updateEntityById(List<TargetStatusFormulaEntity> targetStatusFormulaEntityList);

    /**
     * 根据模型id获取关联表数据
     *
     * @param targetModelId
     * @return
     */
    List<TargetStatusFormulaEntity> getTargetStatusFormulaList(Integer targetModelId);

    /**
     * 根据状态code获取对应的状态下关联表数据
     *
     * @param modelId
     * @param targetDeviceStatus
     * @return
     */
    List<TargetStatusFormulaEntity> getEntityById(Integer modelId, Integer targetDeviceStatus);
}
