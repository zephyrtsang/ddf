package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 产线工位生产情况
 *
 * @author sunwu
 * @Date 2022/9/26 10:12
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class FacProductDetailVO {
    /**
     * 工位Id
     */
    private Integer facId;
    /**
     * 工位名称
     */
    private String facName;

    /**
     * 工位上详细生产情况
     */
    private List<ProductDetail> productDetails;


    @Data
    @Builder
    public static class ProductDetail {
        /**
         * 工单编号
         */
        private String workOrderNumber;
        /**
         * 产品编码
         */
        private String materialCode;
        /**
         * 产品名称
         */
        private String materialName;
        /**
         * 工位上的过站数量，需要去重
         * 完成数量
         */
        private Long completeQuantity;
    }
}
