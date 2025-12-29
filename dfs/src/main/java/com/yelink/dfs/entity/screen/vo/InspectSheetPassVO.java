package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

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
public class InspectSheetPassVO {
    /**
     * 工单号
     */
    private List<InspectSheetDayPassVO> process;
    private List<InspectSheetDayPassVO> firstProduct;
    private List<InspectSheetDayPassVO> lastProduct;
}
