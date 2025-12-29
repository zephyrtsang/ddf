package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 电子料架接口调用参数
 * @author shenzm
 * @Date 2022-11-07 14:55
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ElectronicRackDTO {


    /**
     * 设备id(eui)
     */
    private String devId;
    /**
     * 颜色
     */
    private Integer color;

    /**
     * 库位/灯位
     */
    private String storage;


}
