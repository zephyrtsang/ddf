package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FieldInfoDTO {

    /**
     * 字段
     */
    private String fieldInfo;

    /**
     * 字段名
     */
    private String fieldInfoName;

    /**
     * 字段值
     */
    private String value;
    

    /**
     * 是否为必填项；0:false,1:true
     */
    private Integer required;
    
    /**
     * 是否允许修改；0:false,1:true
     */
    private Integer modify;
    
    /**
     * 是否为时间类型；0:false,1:true
     */
    private Integer timeType;
}
