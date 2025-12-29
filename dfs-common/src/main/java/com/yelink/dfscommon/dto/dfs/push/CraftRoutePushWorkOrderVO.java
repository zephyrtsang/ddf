package com.yelink.dfscommon.dto.dfs.push;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.dto.common.config.BusinessTypeListVO;
import com.yelink.dfscommon.dto.dfs.WorkOrderBasicUnitRelationInsertDTO;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 按工艺路线下推工单的物料行对象
 *
 * @author sunwu
 * @Date 2024/9/10 9:22
 */
@Data
@ToString
public class CraftRoutePushWorkOrderVO extends AbstractPushDTO {

    /**
     * 使用到的编码规则id
     */
    private Integer ruleId;

    /**
     * 目标单据下推物料行信息
     */
    private List<TargetOrderPushMaterialListVO> pushOrderMaterialList;

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TargetOrderPushMaterialListVO {

        /**
         * 源单单据物料行id
         */
        private Integer sourceOrderMaterialId;
        /**
         * 源单单据编号
         */
        private String sourceOrderNumber;
        /**
         * 源单单据物料编码
         */
        private String sourceOrderMaterialCode;
        /**
         * 源单据下推数量
         */
        private Double sourceOrderPushDownQuantity;

        /**
         * 源单据类型编码
         */
        private String sourceOrderType;

        /**
         * 目标单据类型编码
         */
        private String targetOrderType;
        /**
         * 编码规则json
         */
        private String prefixDetail;

        /**
         * 报工系数
         */
        private Double coefficient;
        /**
         * 工艺id
         */
        private Integer craftId;
        /**
         * 工艺编码
         */
        private String craftCode;
        /**
         * 工艺列表
         */
        private List<CraftVO> craftEntities;
        /**
         * 工单工序id
         */
        private String craftProcedureIds;
        /**
         * 工单工序名称
         */
        private String craftProcedureNames;
        /**
         * 关联的工艺工序列表
         */
        private List<CraftProcedureVO> craftProcedureEntities;

        /**
         * 工作中心关联的制造单元列表
         */
        private List<ProductionLineVO> productionLineEntities;
        /**
         * 工作中心关联的班组列表
         */
        private List<TeamVO> teamEntities;
        /**
         * 工作中心关联的设备列表
         */
        private List<DeviceVO> deviceEntities;

        /**
         * 工作中心工单可选制造单元关联资源
         */
        private List<ProductionLineVO> relatedProductionLineEntities;
        /**
         * 工作中心工单可选班组关联资源
         */
        private List<TeamVO> relatedTeamEntities;
        /**
         * 工作中心工单可选设备关联资源
         */
        private List<DeviceVO> relatedDeviceEntities;
        /**
         * 关联的生产订单
         */
        private String productOrderNumber;
        /**
         * 关联的销售订单
         */
        private String saleOrderNumber;
        /**
         * 产品名称
         */
        private String materialName;

        /**
         * 产品编码
         */
        private String materialCode;
        /**
         * 物料字段
         */
        private MaterialEntity materialFields;
        /**
         * 特征参数skuId
         */
        private Integer skuId;
        /**
         * 生产订单下推批数
         */
        private Integer pushTimes;
        /**
         * 关联的工作中心id
         */
        private Integer workCenterId;
        /**
         * 工作中心名称
         */
        private String workCenterNames;
        /**
         * 关联的工作中心
         */
        private List<WorkCenterEntity> workCenterEntities;
        /**
         * 计划批数
         */
        private Double plannedBatches;

        /**
         * 每批计划数
         */
        private Double plansPerBatch;

        /**
         * 实际批数
         */
        private Double actualBatches;

        /**
         * 供应商
         */
        private String supplierCode;
        /**
         * 委外供应商
         */
        private String supplierName;

        /**
         * 是否为委外工序(默认为否)
         */
        private Integer isSubContractingOperation;
        /**
         * 派工状态
         */
        private String assignmentState;
        /**
         * 优先级
         */
        private String priority;

        /**
         * 产线id
         */
        private Integer lineId;
        /**
         * 班组id
         */
        private Integer teamId;
        /**
         * 设备id
         */
        private Integer deviceId;
        /**
         * 工序配置的供应商
         */
        private List<CommonType> suppliers;

        /**
         * 本次下推数量/工单的计划数量
         */
        private Double planQuantity;

        /**
         * 客户编码
         */
        private String customerCode;

        /**
         * 客户名称
         */
        private String customerName;

        /**
         * 客户物料编码
         */
        private String customerMaterialCode;

        /**
         * 客户物料名称
         */
        private String customerMaterialName;

        /**
         * 开始时间
         */
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        private Date startDate;

        /**
         * 截止时间
         */
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        private Date endDate;

        /**
         * 业务类型
         */
        private String businessType;

        /**
         * 业务类型下的单据类型
         */
        private String orderType;

        /**
         * 可选的业务类型列表以及对应的单据类型列表
         */
        List<BusinessTypeListVO> businessTypeListVOS;

        /**
         * 是否允许编辑(一些业务场景需要控制单据类型能否编辑)
         */
        private Boolean isEdit;

        /**
         * 包装方案编码
         */
        private String packageSchemeCode;

        /**
         * 客户物料规格
         */
        private String customerSpecification;
        /**
         * 工单关联资源--制造单元
         */
        @TableField(exist = false)
        private List<Integer> relevanceLineIds;

        /**
         * 工单关联资源--设备
         */
        private List<Integer> relevanceDeviceIds;

        /**
         * 工单关联资源--班组
         */
        private List<Integer> relevanceTeamIds;

        /**
         * 工单拓展字段1
         */
        private String workOrderExtendFieldOne;
        /**
         * 工单拓展字段2
         */
        private String workOrderExtendFieldTwo;
        /**
         * 工单拓展字段3
         */
        private String workOrderExtendFieldThree;
        /**
         * 工单拓展字段4
         */
        private String workOrderExtendFieldFour;
        /**
         * 工单拓展字段5
         */
        private String workOrderExtendFieldFive;

        /**
         * 工单拓展字段6
         */
        private String workOrderExtendFieldSix;
        /**
         * 工单拓展字段7
         */
        private String workOrderExtendFieldSeven;
        /**
         * 工单拓展字段8
         */
        private String workOrderExtendFieldEight;
        /**
         * 工单拓展字段9
         */
        private String workOrderExtendFieldNine;
        /**
         * 工单拓展字段10
         */
        private String workOrderExtendFieldTen;
        /**
         * 工单物料拓展字段1
         */
        private String workOrderMaterialExtendFieldOne;
        /**
         * 工单物料拓展字段2
         */
        private String workOrderMaterialExtendFieldTwo;
        /**
         * 工单物料拓展字段3
         */
        private String workOrderMaterialExtendFieldThree;
        /**
         * 工单物料拓展字段4
         */
        private String workOrderMaterialExtendFieldFour;
        /**
         * 工单物料拓展字段5
         */
        private String workOrderMaterialExtendFieldFive;
        /**
         * 工单物料拓展字段6
         */
        private String workOrderMaterialExtendFieldSix;
        /**
         * 工单物料拓展字段7
         */
        private String workOrderMaterialExtendFieldSeven;
        /**
         * 工单物料拓展字段8
         */
        private String workOrderMaterialExtendFieldEight;
        /**
         * 工单物料拓展字段9
         */
        private String workOrderMaterialExtendFieldNine;
        /**
         * 工单物料拓展字段10
         */
        private String workOrderMaterialExtendFieldTen;

        /**
         * 工单名称
         */
        private String workOrderName;

        /**
         * 业务主体编码
         */
        private String businessUnitCode;
        /**
         * 业务主体名称
         */
        private String businessUnitName;
        /**
         * 生产基本单元关联关系
         */
        private List<WorkOrderBasicUnitRelationInsertDTO> productBasicUnits;
        /**
         * id(一些需要特殊逻辑处理传递的id，作为唯一标识)
         */
        private Integer dealId;

    }


}
