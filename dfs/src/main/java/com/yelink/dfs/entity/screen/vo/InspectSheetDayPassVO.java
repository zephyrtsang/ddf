package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 检验不良
 * @author sunwu
 * @Date 2022/10/12 14:30
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class InspectSheetDayPassVO {
    /**
     * 工单号
     */
    private String dateSrt;
    /**
     * 物料编码
     */
    private Double passRate;

}
