package com.yelink.dfs.open.v2.material.vo;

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
public class MaterialProcessAssemblyVO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 理论寿命
     */
    @Schema(description = "理论寿命")
    private Double theoryLife;

    /**
     * 寿命单位
     */
    @Schema(description = "寿命单位")
    private String lifeUnit;

    /**
     * 寿命通知上限
     */
    @Schema(description = "寿命通知上限")
    private Double lifeNoticeUp;

}
