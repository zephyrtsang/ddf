package com.yelink.dfscommon.dto.screen;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * 作业工单
 *
 * @author 
 * @Date 2022-07-15 11:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PreviousProcedureDTO {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    private Integer lineModelId;
    
    /**
     * 完成数
     */
    private Double finishCount;

    /**
     * 订单数
     */
    private Integer orderCount;

    /**
     * dto
     */
    private List<ProcedureDTO> dtos;

}
