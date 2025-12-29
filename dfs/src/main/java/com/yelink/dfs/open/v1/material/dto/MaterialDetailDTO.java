package com.yelink.dfs.open.v1.material.dto;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialDetailDTO extends BasePageDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    protected String code;

    /**
     * 物料编码
     */
    @Schema(description = "物料名称")
    protected String name;

    /**
     * skuId
     */
    @Schema(description = "skuId")
    protected Integer skuId;

    @Schema(description = "是否仅查询简单的信息（不包含关联的数据）")
    private Boolean isShowSimpleInfo;
}
