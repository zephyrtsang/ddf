package com.yelink.dfs.entity.target.record.dto;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工单工序报工出参
 *
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ReportLineAuditSelectDTO extends BasePageDTO {

    @Schema(description = "报工记录id")
    @NotNull
    private Integer reportLineId;

}
