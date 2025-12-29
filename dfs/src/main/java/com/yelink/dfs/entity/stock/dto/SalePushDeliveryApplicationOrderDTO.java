package com.yelink.dfs.entity.stock.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatContainer;
import com.yelink.dfscommon.dto.dfs.push.SourceOrderPushDownMaterialListVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author sunwu
 * @Date 2024/9/10 9:22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SalePushDeliveryApplicationOrderDTO {
    private String pushDownOrigin;

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PushOrderReq {
        /**
         * 下推规则id
         */
        private Integer itemId;
        /**
         * 原单据物料行信息
         */
        @UnitFormatContainer
        private List<SourceOrderPushDownMaterialListVO> sourcePushDownMaterialList;

        /**
         * 使用到的编码规则id
         */
        private Integer ruleId;

        @UnitFormatContainer
        private List<PushMaterialListVO> pushOrderMaterialList;
    }

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PushMaterialListVO {
        /**
         * 源单单据物料行id
         */
        private Integer sourceOrderMaterialId;
        /**
         * 源单单据编号
         */
        private String sourceOrderNumber;

        private String prefixDetail;
        /**
         * 申请单号
         */
        String applicationNum;

        /**
         * 关联的销售订单物料行ID
         */
        private Integer relateOrderMaterialId;
        /**
         * 物料编码
         */
        private Integer materialId;
        @UnitColumn
        private String materialCode;
        /**
         * 物料名称
         */
        private String materialName;
        /**
         * 产品类型
         */
        private Integer materialType;
        /**
         * 特征参数skuId
         */
        private Integer skuId;

        private MaterialEntity materialFields;

        /**
         * 本次下推数量
         */
        @UnitFormatColumn
        private Double thisPushDownQuantity;

        /**
         * 订单id
         */
        private Integer saleOrderId;

        /**
         * 订单编号(销售订单)
         */
        private String saleOrderNumber;

        /**
         * 计划出货时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        private Date planDeliveryTime;
        /**
         * 申请人
         */
        private String applicant;
        /**
         * 备注
         */
        private String remark;
        /**
         *
         * 单据类型
         */
        private String orderType;


        /**
         * 业务类型
         */
        private String businessType;

        /**
         * ERP关联物料行id
         */
        private String externalMaterialId;

        /**
         * 是否赠品,0非赠品、1赠品
         */
        private Boolean isGift;

        /**
         * 物料数量
         */
        @UnitFormatColumn
        private Double amount;
        /**
         * 销售数量
         */
        @UnitFormatColumn
        private Double salesQuantity;
        /**
         * 客户物料编码
         */
        private String customerMaterialCode;
        /**
         * 客户物料名称
         */
        private String customerMaterialName;
        /**
         * 要货日期
         */
        @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
        private Date requireGoodsDate;

        /**
         * 业务主体编码
         */
        private String businessUnitCode;
        /**
         * 业务主体名称
         */
        private String businessUnitName;

        /**
         * 销售出货单单扩展字段1
         */
        private String deliveryApplicationExtendFieldOne;
        /**
         * 销售出货单单扩展字段2
         */
        private String deliveryApplicationExtendFieldTwo;
        /**
         * 销售出货单单扩展字段3
         */
        private String deliveryApplicationExtendFieldThree;
        /**
         * 销售出货单单扩展字段4
         */
        private String deliveryApplicationExtendFieldFour;
        /**
         * 销售出货单单扩展字段5
         */
        private String deliveryApplicationExtendFieldFive;
        /**
         * 销售出货单单扩展字段6
         */
        private String deliveryApplicationExtendFieldSix;
        /**
         * 销售出货单单扩展字段7
         */
        private String deliveryApplicationExtendFieldSeven;
        /**
         * 销售出货单单扩展字段8
         */
        private String deliveryApplicationExtendFieldEight;
        /**
         * 销售出货单单扩展字段9
         */
        private String deliveryApplicationExtendFieldNine;
        /**
         * 销售出货单单扩展字段10
         */
        private String deliveryApplicationExtendFieldTen;

        /**
         * 销售出货单物料扩展字段1
         */
        private String deliveryApplicationMaterialExtendFieldOne;
        /**
         * 销售出货单物料扩展字段2
         */
        private String deliveryApplicationMaterialExtendFieldTwo;
        /**
         * 销售出货单物料扩展字段3
         */
        private String deliveryApplicationMaterialExtendFieldThree;
        /**
         * 销售出货单物料扩展字段4
         */
        private String deliveryApplicationMaterialExtendFieldFour;
        /**
         * 销售出货单物料扩展字段5
         */
        private String deliveryApplicationMaterialExtendFieldFive;
        /**
         * 销售出货单物料扩展字段6
         */
        private String deliveryApplicationMaterialExtendFieldSix;
        /**
         * 销售出货单物料扩展字段7
         */
        private String deliveryApplicationMaterialExtendFieldSeven;
        /**
         * 销售出货单物料扩展字段8
         */
        private String deliveryApplicationMaterialExtendFieldEight;
        /**
         * 销售出货单物料扩展字段9
         */
        private String deliveryApplicationMaterialExtendFieldNine;
        /**
         * 销售出货单物料扩展字段10
         */
        private String deliveryApplicationMaterialExtendFieldTen;

    }

}
