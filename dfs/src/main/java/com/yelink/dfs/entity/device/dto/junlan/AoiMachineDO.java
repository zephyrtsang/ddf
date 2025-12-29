package com.yelink.dfs.entity.device.dto.junlan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @description (君兰)用于AOI设备对接的实体类
 * @Date 2022/1/21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AoiMachineDO {

    // 别人家数据库字段的命名方式
    /**
     * aoi的条码集
     */
    private String Reserved1byInt;
    /**
     * 条码
     */
    private String Barcode;
    /**
     * 扫描时间
     */
    private String InspectTime;
    /**
     * aoi的状态
     */
    private String Result;


}
