package com.yelink.dfscommon.common.unit.config;

/**
 * 单位相关码值格式化接口
 * <p>实现类需由spring容器管理</p>
 * @author idea
 */
public interface UnitCodeFormatter {
    /**
     * 格式化码值
     * 该方法在涉及到阻塞的流程时，最好加上redis缓存
     * @param originCode 原始码值
     * @return 转换后的码值
     */
    String format(String originCode);
}
