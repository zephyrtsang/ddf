package com.yelink.dfs.service.order;

import com.yelink.dfs.entity.order.dto.WorkOrderMaterialListPageDTO;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListMaterialEntity;

import java.util.List;

/**
 * 生产工单用料清单增强服务
 * <p>
 * 负责为生产工单用料清单查询结果添加附加信息，支持按需加载：
 * - relatedMaterialList: 关联的物料列表
 * - sum: 统计汇总信息
 *
 * @author AI Assistant
 * @date 2025/10/14
 */
public interface WorkOrderMaterialListEnrichmentService {

    /**
     * 设置附加信息
     *
     * @param records       用料清单记录列表
     * @param queryAddition 附加查询信息列表
     */
    void setAdditionInfo(List<WorkOrderMaterialListEntity> records, List<String> queryAddition);

    /**
     * 计算用料清单统计数据
     *
     * @param records 用料清单记录列表
     * @return 统计结果对象
     */
    WorkOrderMaterialListPageDTO calculateStatistics(List<WorkOrderMaterialListEntity> records);

    /**
     * 计算物料明细统计数据
     *
     * @param materials 物料明细列表
     * @return 统计结果对象
     */
    WorkOrderMaterialListPageDTO calculateMaterialStatistics(List<WorkOrderMaterialListMaterialEntity> materials);
}

