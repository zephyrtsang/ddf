package com.yelink.dfscommon.dto.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-07 15:26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CustomerMaterialByMaterialDTO {

    /**
     * 物料id
     */
    private String materialCode;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 客户物料列表
     */
    private List<CustomerMaterialDTO> customerMaterials;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomerMaterialDTO {
        /**
         * 客户编号
         */
        private String customerCode;

        /**
         * 供应商物料编码
         */
        private String customerMaterialCode;

        /**
         * 供应商物料名称
         */
        private String customerMaterialName;

        /**
         * 供应商物料规格
         */
        private String customerMaterialStandard;

        /**
         * 供应商物料状态
         */
        private Integer state;

        /**
         * 备注
         */
        private String remark;
    }

}
