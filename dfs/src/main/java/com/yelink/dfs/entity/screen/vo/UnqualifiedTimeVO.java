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
public class UnqualifiedTimeVO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 合格率
     */
    private Double passRate;
    /**
     * 不良次数
     */
    private Integer unqualified;
    /**
     * 时间
     */
    private String dateStr;

}
