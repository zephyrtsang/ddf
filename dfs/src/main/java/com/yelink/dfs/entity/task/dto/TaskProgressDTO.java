package com.yelink.dfs.entity.task.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;


/**
 * @Description: 任务
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskProgressDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 单据类型
     */
    private String orderCategory;

    /**
     * 单据编码
     */
    private String orderNumber;

    /**
     * 物料行
     */
    private Long materialLineId;

}
