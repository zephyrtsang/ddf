package com.yelink.dfscommon.dto.common.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 *
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FormFieldGlobalUpdateDTO implements Serializable {

    /**
     * 字段配置类型
     */
    private String fieldConfType;

    /**
     * 字段配置名称
     */
    private String fieldConfName;

    /**
     * 字段配置值(多个按英文逗号分隔)
     */
    private String fieldConfValue;


}
