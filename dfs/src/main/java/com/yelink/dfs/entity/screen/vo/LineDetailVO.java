package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author xiong
 * @Date 2021/10/19 11:36
 * 产线情况
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class LineDetailVO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 产线id
     */
    private Integer lineId;
    /**
     * 产线名称
     */
    private String lineName;
    /**
     * 出勤人数
     */
    private Integer attendance;


}
