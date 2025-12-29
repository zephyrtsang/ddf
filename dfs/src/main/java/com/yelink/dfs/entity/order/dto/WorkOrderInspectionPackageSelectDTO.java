package com.yelink.dfs.entity.order.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 用于工单查询条件的对象
 *
 * @author xiong
 * @Date 2021/12/10 11:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class WorkOrderInspectionPackageSelectDTO extends CommSelectPageDTO {

    private Integer facId;

    private String workOrderNumber;

    private Integer craftProcedureId;
}
