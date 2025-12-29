package com.yelink.dfs.entity.code.dto;

import com.yelink.dfscommon.entity.ams.dto.ProcedureProcessVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yangyang
 * @Description 工单工序统计
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderProcedureProcessDTO {

    /**
     * 工序进度详情
     */
    @Schema(description = "工序进度详情")
    private String procedureProcessDetail;

    private List<ProcedureProcessVO> processVOS;

}
