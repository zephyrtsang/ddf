package com.yelink.dfs.mapper.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import org.springframework.stereotype.Repository;

/**
 * RecordDeviceOeeMapper
 *
 * @author yejiarun
 * @Date 2021-06-03 20:08
 */
@Repository
@DS(DsName.METRICS)
public interface MetricsDeviceOeeMapper extends BaseMapper<MetricsDeviceOeeEntity> {

}
