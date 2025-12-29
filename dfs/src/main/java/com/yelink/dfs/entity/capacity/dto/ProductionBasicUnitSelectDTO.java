package com.yelink.dfs.entity.capacity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description: 生产基本单元查询对象
 * @Author: SQ
 * @Date: 2022/2/18 14:16
 * @Version:1.0
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductionBasicUnitSelectDTO extends ProductionBasicUnitTypeSelectDTO {

    @Schema(description = "生产基本单元类型")
    private List<ProductionBasicUnitTypeDTO> productionBasicUnitTypeDTOS;

}
