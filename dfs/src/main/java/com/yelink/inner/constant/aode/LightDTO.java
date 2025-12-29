package com.yelink.inner.constant.aode;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 调用指示灯传入实体格式
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LightDTO {

    private static final long serialVersionUID = 1L;
    /**
     * 红灯
     */
    @JSONField(name = "LED_R")
    @JsonProperty(value = "LED_R")
    private Integer ledR;

    /**
     * 绿灯
     */
    @JSONField(name = "LED_G")
    @JsonProperty(value = "LED_G")
    private Integer ledG;

    /**
     * 蜂鸣报警器
     */
    @JSONField(name = "LED_P")
    @JsonProperty(value = "LED_P")
    private Integer ledP;

}
