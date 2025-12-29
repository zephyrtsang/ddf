package com.yelink.inner.service;

import com.yelink.dfscommon.entity.DfsStandardMessageEntity;

import java.text.ParseException;

/**
 * @description: 价值流单据处理标准接口
 * @author: xiong
 * @time: 2020/6/8
 */
public interface OrderDataByKafkaService {

    /**
     * 数据处理
     *
     * @throws ParseException
     * @throws IllegalAccessException
     */
    void converterData(DfsStandardMessageEntity kafkaCommandEntity);

}
