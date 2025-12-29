package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/3/7
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReportDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 产量
     */
    private Double finishCount;

    /**
     * 不合格数
     */
    private Double unqualified;

    /**
     * 有效工时
     */
    private Double effectiveHours;

}
