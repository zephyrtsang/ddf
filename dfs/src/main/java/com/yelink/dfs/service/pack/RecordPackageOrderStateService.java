package com.yelink.dfs.service.pack;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.pack.PackageOrderEntity;
import com.yelink.dfs.entity.pack.RecordPackageOrderStateEntity;
import com.yelink.dfs.entity.pack.dto.PackageOrderStateDTO;

import java.util.List;


/**
 * 包装方案Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
public interface RecordPackageOrderStateService extends IService<RecordPackageOrderStateEntity> {

    /**
     * 计算第一次包装到完成的时长(期间减去挂起的时长)
     *
     * @param packageOrderNumber
     * @return
     */
    Double getPackageToFinishedDuration(String packageOrderNumber);

    /**
     * 插入状态
     * @param orderEntity
     */
    void save(PackageOrderEntity orderEntity);

    List<RecordPackageOrderStateEntity> getList(PackageOrderStateDTO dto);
}
