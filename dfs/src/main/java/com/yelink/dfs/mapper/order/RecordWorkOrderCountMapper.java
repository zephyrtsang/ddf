package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.order.RecordWorkOrderCountEntity;
import org.springframework.stereotype.Repository;

/**
 * RecordWorkOrderCountMapper
 *
 * @author huangxiaocheng
 * @Date 2021-06-08 16:20
 */
@Repository
public interface RecordWorkOrderCountMapper extends BaseMapper<RecordWorkOrderCountEntity> {

    /**
     * 检验合格
     *
     * @return
     * @Author huang
     */
    Integer updateQualified(String workOrderNumber, Integer fid);

    /**
     * 检验不合格
     *
     * @return
     * @Author huang
     */
    Integer updateUnQualified(String workOrderNumber, Integer fid);
}
