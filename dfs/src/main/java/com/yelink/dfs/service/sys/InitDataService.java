package com.yelink.dfs.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfscommon.common.service.ImportDataService;

/**
 * @description: 初始化数据服务接口
 * @author: shuang
 * @time: 2023/2/22
 */
public interface InitDataService extends ImportDataService {


    /**
     * 查询导入记录列表
     * @param current
     * @param size
     * @param fileName
     * @param startTime
     * @param endTime
     * @return
     */
    Page<ImportDataRecordEntity> recordList(Integer current, Integer size, String fileName, String startTime, String endTime);
}
