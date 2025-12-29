package com.yelink.dfs.service.impl.datax;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.mapper.datax.MetricsCommonMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

/**
 * @author idea
 */
@Service
@DS(DsName.METRICS)
public class MetricsCommonService {

    @Resource
    private MetricsCommonMapper mapper;

    public boolean exitView(Class<?> clazz){
        TableName annotation = clazz.getAnnotation(TableName.class);
        if(annotation == null) {
            return false;
        }
        return mapper.exitView(annotation.value());
    }
}
