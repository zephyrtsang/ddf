package com.yelink.dfs.open.v2.code.dto;

import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.Map;

/**
 *
 * @author zhuangweiqin
 * @Date 2024-09-06 10:34
 */
@Data
@SuperBuilder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PackageProductCodeInsertDTO extends GenerateAndInsertCodeV2DTO {

    /**
     * 条码类型
     * {@link ProductFlowCodeTypeEnum}
     */
    @Schema(description = """
            条码类型
            6--包装成品码
            """
            , requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Integer type;

    /**
     * 关联单据对象
     * 第一个string为关联单号类型
     * 第二个string为关联单号（可以是生产工单号、销售订单号、采购订单。。。多种单号）
     * 举例说明：
     * 生成订单流水码
     * relatedMap 需传 relatedMap: {"productOrder": "值为具体的生产订单号"}
     */
    @Schema(description = """
            归一方式对象，
            生产工单-包装成品码: "relatedMap": {"workOrder": "生产工单号","workOrderPackage": "生产工单号+包装层级"}}
            """
    )
    private Map<String, String> relatedMap;

}
