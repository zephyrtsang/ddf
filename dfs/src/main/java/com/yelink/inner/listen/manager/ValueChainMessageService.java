package com.yelink.inner.listen.manager;

import com.yelink.dfscommon.entity.DfsStandardMessageEntity;

/**
 * @description: 实时监听各个微服务请求ams时需要从ams中获取的数据
 * @author: zhuangwq
 * @time: 2023/2/14
 */
public interface ValueChainMessageService {

    /**
     * 处理kafka消息
     * @param dfsKafkaMessageEntity
     */
    void dealMessage(DfsStandardMessageEntity dfsKafkaMessageEntity);


}
