package com.yelink.dfs.entity.order.vo;

import com.yelink.dfscommon.entity.TimeRange;
import com.yelink.dfscommon.vo.TopItemVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 实时生产数据小程序 - 获取明细入参
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrder10minDetailVO {
    /**
     * 生产时间
     */
    private TimeRange productionTimeRange;
    /**
     * 生产汇总
     */
    private ProductSummary productSummary;

    /**
     * 不良汇总
     */
    private RecordSummary unqualifiedSummary;
    /**
     * 维修汇总
     */
    private RecordSummary maintainSummary;



    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProductSummary {
        /**
         * 产出数
         */
        private Double produceQuantity;

        /**
         * 不良数量
         */
        private Double unqualifiedQuantity;

        /**
         * 直通数
         */
        private Double directAccessQuantity;

        /**
         * 直通率 = 直通数/(产出数+不良数量)
         */
        private Double directAccessRate;

        /**
         * 投入数量
         */
        private Double inputQuantity;

        /**
         * 打卡人数(上机点)
         */
        private Double workingPeopleQuantity;
    }

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RecordSummary {

        /**
         * 总数： 这里并不是item各项相加，而是流水码去重。因为同一个流水码可能有多个item
         */
        private Double totalCount;
        /**
         * 项
         */
        private List<TopItemVO> items;


        public List<TopItemVO> getTop5() {
            return TopItemVO.getTopN(items, 5);
        }
    }


}
