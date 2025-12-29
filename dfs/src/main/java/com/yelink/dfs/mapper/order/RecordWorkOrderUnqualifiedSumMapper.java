package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedSumEntity;
import org.springframework.stereotype.Repository;

/**
 *
 * @author huangxiaocheng
 * @Date 2021-06-08 16:20
 */
@Repository
public interface RecordWorkOrderUnqualifiedSumMapper extends BaseMapper<RecordWorkOrderUnqualifiedSumEntity> {

    /**
     * 获取不合格数
     *
     * @param workOrderNumber
     * @return
     */
    Double selectUnqualifiedCount(String workOrderNumber);

}
