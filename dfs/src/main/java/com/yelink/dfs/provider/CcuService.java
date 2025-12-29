package com.yelink.dfs.provider;


/**
 * @description: 自动化产线演示接口
 * @author: shuang
 * @time: 2022/11/2
 */
public interface CcuService {

    /**
     * 默认执行次数
     */
   Integer DEFAULT_TIMES = 1;

    /**
     * 调用自动化产线接口进行demo的演示功能
     * @param times 次数
     */
    void startAutoDemo(int times);



}
