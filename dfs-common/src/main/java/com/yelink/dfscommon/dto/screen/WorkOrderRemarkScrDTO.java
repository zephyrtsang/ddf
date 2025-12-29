package com.yelink.dfscommon.dto.screen;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;


/**
 * 工单备注大屏
 *
 * @author
 * @Date 2022-07-15 11:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderRemarkScrDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工单事件(大屏的工单备注信息要用)
     */
    private String workOrderEvent;

    private String materialName;

    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 备注
     */
    private String remark;

}
