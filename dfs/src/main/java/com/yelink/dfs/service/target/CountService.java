package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.EuiMarkEntity;
import com.yelink.dfs.entity.sensor.SensorRecordEntity;
import com.yelink.dfs.entity.target.CountEntity;

import java.util.Date;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-09-16 16:39
 */
public interface CountService extends IService<CountEntity> {

    /**
     * 通过SensorRecordEntity获取计数器的数量
     *
     * @param entity
     * @param countTarget
     * @return
     */
    Double getCountByEntity(SensorRecordEntity entity, String countTarget);

    /**
     * 查询指定时间段内的计数器产量累加值（优化）
     *
     * @param eui
     * @param countTarget
     * @param start
     * @param end
     * @return
     */
    Double getCount(String eui, String countTarget, Date start, Date end);

    /**
     * 节拍专用计数方法，增加计算效率
     *
     * @param eui
     * @param start
     * @param end
     * @return
     */
    Double getCountForLineBeat(String eui, Date start, Date end);


    /**
     * 查询指定时间段内的计数器产量累加值和记录时间
     *
     * @param eui
     * @param countId
     * @param start
     * @param end
     * @return
     */
    EuiMarkEntity getCountAndRecordDate(String eui, Integer countId, Date start, Date end);

    /**
     * 异步插入
     *
     * @param build
     */
    void saveAsync(CountEntity build);

}
