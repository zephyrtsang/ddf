package com.yelink.dfs.entity.task.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;


/**
 * @Description: 工单任务
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderTaskDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 生产订单号
     */
    private String productOrderNumber;

    /**
     * 批次创建人
     */
    private String barCodeCreateBy;
    /**
     * 流水码创建人
     */
    private String flowCodeCreateBy;

    /**
     * 操作日志
     */
    private String log;


}
