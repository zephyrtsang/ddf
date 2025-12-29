package com.yelink.dfscommon.dto.ams.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用料清单的主物料dto
 *
 * @author zhuang
 * @Date 2023/2/16 12:30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaterialListDTO {

    /**
     * 主物料id
     */
    private Integer id;

    /**
     * 主物料编码
     */
    private String materialCode;

    /**
     * 主计划数量
     */
    private Double planQuantity;

    /**
     * 分子
     */
    private Double numerator;

    /**
     * 分母
     */
    private Double denominator;

    /**
     * 库存数量
     */
    private Double stockQuantity;

    /**
     * 主料与辅料对应关系
     */
    private List<SubstitutesMaterialListDTO> substitutesMaterialListDTOS;

    @Schema(description = "业务单元编码")
    private String businessUnitCode;

}
