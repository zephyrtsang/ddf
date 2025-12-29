package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitInputRecordEntity;
import com.yelink.dfs.open.v2.order.dto.WorkOrderBasicUnitInputRecordQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderBasicUnitInputRecordSelectDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderBasicUnitInputRecordVO;

/**
 * @author idea
 */
public interface WorkOrderBasicUnitInputRecordService extends IService<WorkOrderBasicUnitInputRecordEntity> {
    Page<WorkOrderBasicUnitInputRecordVO> getPage(WorkOrderBasicUnitInputRecordQueryDTO dto);

    /**
     * 查询投产记录列表
     * @param dto
     * @return
     */
    Page<WorkOrderBasicUnitInputRecordVO> getList(WorkOrderBasicUnitInputRecordSelectDTO dto);
}
