package com.yelink.dfscommon.entity;

import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author 截断表任务进度
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TruncateTaskProgress {

    /**
     * 任务关联的模块
     */
    private String module;
    /**
     * 共几张表
     */
    private Integer totalNum;
    /**
     * 当前到第几张
     */
    private Integer curNum;
    /**
     * 当前操作的表名
     */
    private String curTable;
    /**
     * 完成状态
     */
    private Boolean finished;


    /**
     * 完成率
     */
    private String finishRate;

    public String getFinishRate() {
        double rate;
        if(totalNum == null || curNum == null || totalNum == 0) {
            rate = 0d;
        }else {
            rate = curNum.doubleValue() / totalNum.doubleValue();
        }
        return MathUtil.doubleToPercent(rate);
    }
}
