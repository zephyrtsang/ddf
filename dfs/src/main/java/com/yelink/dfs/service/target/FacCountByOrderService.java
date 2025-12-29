package com.yelink.dfs.service.target;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/5/21
 */
public interface FacCountByOrderService {

    /**
     * 计数器累计数存入缓存
     *
     * @param fid
     * @param count
     * @param workOrderNumber
     */
    void putTempCountIntoRedis(Integer fid, Double count, String workOrderNumber);
}
