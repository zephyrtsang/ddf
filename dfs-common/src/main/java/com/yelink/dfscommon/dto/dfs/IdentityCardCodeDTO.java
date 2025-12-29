package com.yelink.dfscommon.dto.dfs;

import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class IdentityCardCodeDTO {

    /**
     * 身份牌
     */
    @Schema(description = "身份牌")
    private String identityCard;

    /**
     * 条码
     */
    @Schema(description = "条码")
    private String code;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    private String workOrderNumber;

    /**
     * 工位id
     */
    @Schema(description = "工位id")
    private Integer fid;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    private Integer craftProcedureId;

    /**
     * 操作人
     */
    @Schema(description = "操作人")
    private String username;

    /**
     * 是否添加过站记录，默认为true
     */
    @Schema(description = "是否添加过站记录，默认为true")
    private Boolean isAddCodeRecord;

    public Boolean getIsAddCodeRecord() {
        if (isAddCodeRecord == null) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    /**
     * 工序检验项集合
     */
    @Schema(description = "工序检验项集合")
    private List<ProcedureInspectionConfigEntity> procedureInspectionConfigEntityList;

}
