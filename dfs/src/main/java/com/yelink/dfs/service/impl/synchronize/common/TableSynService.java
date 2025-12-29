package com.yelink.dfs.service.impl.synchronize.common;

/**
 * @author huangxiaocheng
 * @description: 同步各表数据
 * @time 2021/8/26 10:25
 */
public interface TableSynService {

    /**
     * 同步数据
     *
     * @param data
     * @return
     */
    void deal(String data);
}
