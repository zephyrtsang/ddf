package com.yelink.dfs.entity.target;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2021-03-03 12:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BindEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 实例个体id
     */
    private Integer instanceId;

    /**
     * 对象类型
     */
    private String instanceType;

    /**
     * 采集器id
     */
    private Integer collectId;

    /**
     * 采集器类型
     */
    private String collectType;

    /**
     * 采集器名称
     */
    private String collectName;

    /**
     * 采集器编号
     */
    private String collectCode;


}
