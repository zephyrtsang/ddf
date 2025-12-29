package com.yelink.dfs.entity.device.dto.junlan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @description (君兰)用于打标机设备对接的实体类
 * @Date 2022/1/21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MarkingMachineDO {

    // 别人家数据库字段的命名方式
    /**
     * 条码集
     */
    private String Boardid;
    /**
     * 条码
     */
    private String ReadyBarcode;
    /**
     * 条码集内的第几个条码
     */
    private String Blockid;
    /**
     * 打标时间
     */
    private String Time;


}
