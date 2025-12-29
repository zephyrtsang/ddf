package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.record.RecordDeviceDayUnionEntity;

import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-22 15:02
 */
public interface RecordDeviceDayUnionService extends IService<RecordDeviceDayUnionEntity> {

    /**
     * 获取列表
     *
     * @param start
     * @param end
     * @param current
     * @param size
     * @return
     */
    Page<RecordDeviceDayUnionEntity> getList(Integer deviceId, String start, String end, Integer current, Integer size);

    /**
     * 获取OEE曲线
     *
     * @param dateType
     * @param start
     * @param end
     * @return
     */
    Map<String, RecordDeviceDayUnionEntity> getOEELine(Integer deviceId, String dateType, String start, String end);

    /**
     * 计算设备各项数据
     *
     * @param entity
     */
    void calculateRate(RecordDeviceDayUnionEntity entity);

    /**
     * 导出excel
     *
     * @param deviceId
     * @param start
     * @param end
     * @param response
     */
    void export(Integer deviceId, String start, String end, HttpServletResponse response);
}
