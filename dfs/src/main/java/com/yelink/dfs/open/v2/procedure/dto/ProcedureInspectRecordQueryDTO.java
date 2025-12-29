package com.yelink.dfs.open.v2.procedure.dto;

import com.yelink.filter.domain.QueryDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhenghengqiu
 * @Date 2025/3/24 16:26
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureInspectRecordQueryDTO extends QueryDTO<QueryDTO.QueryCriteriaDTO> {

    /**
     * 附加查询信息
     */
    @Schema(description =
            """
                    materialFields: 查询关联的物料信息
                    workOrderEntity: 查询关联的工单信息
                    inspectionEntity: 查询关联的工序检验项信息
                    """)
    private List<String> queryAddition = new ArrayList<>();

}
