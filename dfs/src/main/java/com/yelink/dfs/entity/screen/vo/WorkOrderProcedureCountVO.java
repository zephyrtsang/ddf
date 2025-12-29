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
public class WorkOrderProcedureCountVO {
    /**
     * 工单号
     */
    private String workOrderNumber;
    /**
     * 工单名称
     */
    private String materialName;
    /**
     * 直通率
     */
    private Double throughRate;

    /**
     * 工位上详细生产情况
     */
    private List<FacProductDetail> facProductDetails;


    @Data
    @Builder
    public static class FacProductDetail {
        
        /**
         * 工位id
         */
        private Integer facId;
        
        /**
         * 产品编码
         */
        private String facName;
        
        /**
         * 良率
         */
        private Double passRate;
        
        /**
         * 完成数量
         */
        private Long completeCount;
        
        /**
         * 在制数
         */
        private Long creatingCount;
    }
}
