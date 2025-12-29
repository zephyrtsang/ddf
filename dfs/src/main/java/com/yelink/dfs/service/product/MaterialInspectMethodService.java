package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.entity.dfs.material.MaterialInspectMethodEntity;
import com.yelink.dfs.entity.product.dto.CheckInspectSchemeDTO;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-19 16:35
 */
public interface MaterialInspectMethodService extends IService<MaterialInspectMethodEntity> {

    /**
     * 读取产品检验控制配置，工艺工序的检验方案控制配置（检验对应检验类型的送检单，合格才能通过）
     * 场景：工单投产/报工/完工
     *
     * @param dto
     * entity                          简单的工单信息
     * materialInspectMethodCode       物料检验方案控制方式
     * craftProcedureInspectMethodCode 工艺工序检验方案控制方式
     * abnormalBehavior                异常行为（投产/报工/完工）
     * @return
     */
    void checkInspectSchemeController(CheckInspectSchemeDTO dto);

}
