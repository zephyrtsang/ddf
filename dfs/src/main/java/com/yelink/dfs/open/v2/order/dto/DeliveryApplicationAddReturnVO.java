package com.yelink.dfs.open.v2.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Author zm
 * @Date: 2025/4/1
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryApplicationAddReturnVO {

    @Schema(description = "销售出货单编号")
    private  String applicationNum;
    @Schema(description = "物料行id")
    private List<Integer> deliveryApplicationMaterialIds;

}
