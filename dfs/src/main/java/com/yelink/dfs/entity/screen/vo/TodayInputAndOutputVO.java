package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author xiong
 * @Date 2021/10/19 17:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TodayInputAndOutputVO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 投入量
     */
    private Double input;
    /**
     * 产出量
     */
    private Double output;
    /**
     * 时间
     */
    private String time;
    /**
     * 在制数
     */
    private Double inProductionQuantity;
    /**
     * 标准值
     */
    private Double standardValue;
}
