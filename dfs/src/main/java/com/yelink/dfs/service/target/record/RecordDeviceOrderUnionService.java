package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.record.RecordDeviceOrderUnionEntity;

import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-22 11:47
 */
public interface RecordDeviceOrderUnionService extends IService<RecordDeviceOrderUnionEntity> {

    /**
     * 获取设备联合表数据
     *
     * @param orders
     * @param current
     * @param size
     * @return
     */
    Page<RecordDeviceOrderUnionEntity> getList(Integer deviceId, String orders, Integer current, Integer size);

    /**
     * 按批次查看曲线
     *
     * @param deviceId
     * @param orders
     * @return
     */
    Map<String, RecordDeviceOrderUnionEntity> getOEELine(Integer deviceId, String orders);

    /**
     * 按批次导出excel
     *
     * @param deviceId
     * @param orders
     * @param response
     */
    void export(Integer deviceId, String orders, HttpServletResponse response);
}
