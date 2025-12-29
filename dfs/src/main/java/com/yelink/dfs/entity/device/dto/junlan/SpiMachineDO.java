package com.yelink.dfs.entity.device.dto.junlan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @description (君兰)用于Spi设备对接的实体类
 * @Date 2022/4/2
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SpiMachineDO {

    // 别人家数据库字段的命名方式
    /**
     * 条码
     */
    private String Symbol;
    /**
     * 检测时间
     */
    private String InspectTime;
    /**
     * 不良元件数
     */
    private String NgEntity;
    /**
     * 拼板数量
     */
    private String Reserved1byShort;
    /**
     * NG拼板数量
     */
    private String Reserved2byShort;
    /**
     * 检测结果
     */
    private String Result;


}
