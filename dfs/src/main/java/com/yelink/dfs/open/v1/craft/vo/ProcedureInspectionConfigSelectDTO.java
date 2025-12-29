package com.yelink.dfs.open.v1.craft.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yangyang
 * @Description 工艺工序检验查询条件
 * @Date 2022/5/6 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureInspectionConfigSelectDTO extends BaseSortPageDTO {
    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer craftProcedureId;

    /**
     * 关联的工序检验项id
     */
    @Schema(description = "关联的工序检验项id")
    private List<Integer> procedureInspectionIds;

    /**
     * 关联的工序检验项编码
     */
    @Schema(description = "关联的工序检验项编码")
    private String procedureInspectionCode;

    /**
     * 关联的工序检验项名称
     */
    @Schema(description = "关联的工序检验项名称")
    private String procedureInspectionName;

    /**
     * 检验类型编码
     */
    @Schema(description = "检验类型编码")
    @TableField(value = "inspect_type")
    private String inspectType;


}
