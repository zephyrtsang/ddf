package com.yelink.dfs.open.v2.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 销售订单实体
 * @author zhuangweiqin
 * @Date 2022-08-22 15:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryApplicationV2SelectDTO {


    /**
     * 单据编号
     */
    @Schema(description = "单据编号，单据编号和单据id不能同时为null")
    private String orderNumber;

    /**
     * 单据ID
     */
    @Schema(description = "单据ID,单据编号和单据id不能同时为null")
    private Integer orderId;



    /**
     * 附加查询信息
     */
    @Schema(description = "附加查询信息:deliveryApplicationEntity:主数据信息、deliveryApplicationMaterialEntity:物料行基础信息")
    private List<String> queryAddition;

    public List<String> getQueryAddition() {
        return CollectionUtils.isEmpty(queryAddition) ? new ArrayList<>() : queryAddition;
    }
}
