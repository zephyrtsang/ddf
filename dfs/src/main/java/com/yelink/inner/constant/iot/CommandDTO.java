package com.yelink.inner.constant.iot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 调用iot料架点灯实体列
 * @author shenzm
 * @Date 2022-11-07 14:55
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CommandDTO {

    /**
     * 产品key
     */
    private String productKey;

    /**
     * 设备编码
     */
    private String devName;

    /**
     * 点灯对应参数
     */
    private String inputParams;

}
