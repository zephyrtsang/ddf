package com.yelink.dfs.service.furnace;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.furnace.LaboratoryReportSpecimenEntity;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-08-04 15:34
 */
public interface LaboratoryReportSpecimenService extends IService<LaboratoryReportSpecimenEntity> {
    /**
     * 根据化验编号查询
     * @param affirNumber
     * @return
     */
    LaboratoryReportSpecimenEntity get(String affirNumber);
}
