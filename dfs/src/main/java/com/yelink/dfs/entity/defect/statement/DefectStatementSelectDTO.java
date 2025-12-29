package com.yelink.dfs.entity.defect.statement;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 质量报表查询条件
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefectStatementSelectDTO extends CommSelectPageDTO {

    /**
     * 查询类型
     */
    @NotBlank
    private String showType;

    /**
     * 记录日期开始时间
     */
    private String recordDateStart;
    /**
     * 记录日期结束时间
     */
    private String recordDateEnd;
    /**
     * 时间范围类型
     */
    private String dateRange;

    /**
     * 产线名称
     */
    private String lineName;
    /**
     * 产品名称
     */
    private String materialName;

    /**
     * 产品编码
     */
    private String materialCode;
    /**
     * 不良类型名称
     */
    private String defectTypeName;
    /**
     * 不良名称
     */
    private String defectName;

    private List<String> materialCodes;
    private List<String> defectTypes;
}
