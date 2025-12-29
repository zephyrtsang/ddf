package com.yelink.dfs.open.v1.craft.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import com.yelink.dfscommon.dto.MaterialEntityOpenSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author shenzm
 * @Date 2022/10/11 20:12
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CraftOpenSelectDTO extends CommSelectPageDTO {
    /**
     * 工艺编号
     */
    @Schema(description = "工艺编号")
    private String code;
    /**
     * 工艺名称
     */
    @Schema(description = "工艺名称")
    private String name;

    @Schema(description = "工艺状态")
    private String state;

    @Schema(description = "批准人")
    private String approver;

    @Schema(description = "物料id")
    private Integer materialId;

    @Schema(description = "版本")
    private String version;

    @Schema(description = "排序字段 默认创建时间排序，createTime--创建时间，updateTime--更新时间")
    private String sortField;

    @Schema(description = "是否顺序排序 true/false")
    private Boolean isAsc;

    @Schema(description = "物料字段")
    private MaterialEntityOpenSelectDTO materialFields;
}
