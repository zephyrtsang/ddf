package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author xiong
 * @Date 2021/10/19 17:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TodayWokOrderPassRateVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 工单号
     */
    private String workOrderNumber;

    private String workOrderName;
    /**
     * 在制数
     */
    private List<TodayUnqualifiedTimeVO> vos;

}
