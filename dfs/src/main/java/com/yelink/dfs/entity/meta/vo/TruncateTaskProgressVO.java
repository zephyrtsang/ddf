package com.yelink.dfs.entity.meta.vo;

import com.yelink.dfscommon.entity.TruncateTaskProgress;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TruncateTaskProgressVO {
    /**
     * 完成率
     */
    private String finishRate;

    /**
     * 共几张表
     */
    private Integer totalNum;
    /**
     * 当前到第几张
     */
    private Integer curNum;

    /**
     * 有执行的子任务
     */
    private List<TruncateTaskProgress> runList;
    /**
     * 未执行 / 服务异常 子任务
     */
    private List<TruncateTaskProgress> unExecutedList;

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
