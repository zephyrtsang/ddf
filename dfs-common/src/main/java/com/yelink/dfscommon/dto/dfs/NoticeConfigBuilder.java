package com.yelink.dfscommon.dto.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.dto.AppMessageDataV2DTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.List;
import java.util.Map;


/**
 * 消息通知实体
 *
 * @author xiong
 * @Date 2021/11/3 10:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class NoticeConfigBuilder {

    /**
     * 通知配置ID
     */
    private Integer noticeConfigId;

    /**
     * 消息通知名称
     */
    private String infoNoticeName;

    /**
     * 通知内容
     */
    private String noticeContent;

    /**
     * 通知人员
     */
    private List<String> usernames;

    /**
     * 唯一标识
     */
    private String redisKey;

    /**
     * 通知类型
     */
    private String noticeType;

    /**
     * 消息发送人员
     */
    private String sendUsername;

    /**
     * 工序id
     */
    private String procedureId;

    /**
     * 工序名称
     */
    private String procedureName;

    /**
     * 前工序名称
     */
    private String preProcedureName;

    /**
     * 后工序名称
     */
    private String backProcedureName;

    /**
     * 制造单元id
     */
    private Integer lineId;

    /**
     * 制造单元名称
     */
    private String lineName;

    /**
     * 生产工单号
     */
    private String workOrderNumber;

    /**
     * 生产订单号
     */
    private String productOrderNumber;

    /**
     * 生产数量
     */
    private Double productionQuantity;

    /**
     * 销售订单号
     */
    private String saleOrderNumber;

    /**
     * 销售数量
     */
    private Double salesQuantity;


    /**
     * 客户编码
     */
    private String customerCode;
    /**
     * 客户名称
     */
    private String customerName;


    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;
    /**
     * 物料规格
     */
    private String materialStandard;

    /**
     * 下单数量
     */
    private Double orderQuantity;

    /**
     * 下单时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String orderDate;

    /**
     * 交货日期
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String deliveryDate;

    /**
     * 退货数量
     */
    private Double returnNumber;

    /**
     * 退货原因
     */
    private String returnReason;

    /**
     * 不良原因
     */
    private String defectReason;

    /**
     * 不良数量
     */
    private Double defectNum;

    /**
     * 不良率
     */
    private Double defectRate;

    /**
     * 不良数量阈值
     */
    private Double defectNumThreshold;

    /**
     * 不良率阈值
     */
    private Double defectRateThreshold;

    /**
     * 不良名称
     */
    private String defectName;

    /**
     * 采购订单号
     */
    private String purchaseCode;

    /**
     * 状态
     */
    private String stateName;
    /**
     * 审批状态
     */
    private String approvalStateName;
    /**
     * 单号
     */
    private String orderNumber;
    /**
     * 订单编号
     */
    private String orderCode;
    /**
     * 关联销售订单编号
     */
    private String relateSaleOrderNumber;

    /**
     * 变更前状态
     */
    private String preState;

    /**
     * 状态变更时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String stateChangeTime;

    /**
     * 工作中心id
     */
    private Integer workCenterId;
    /**
     * 工作中心名称
     */
    private String workCenterName;

    /**
     * 基本生产单元名称
     */
    private String productionBasicUnitName;

    /**
     * 异常处理人
     */
    private String exceptionDealName;
    /**
     * 异常耗时
     */
    private String exceptionCost;
    /**
     * 异常信息
     */
    private String exceptionInfo;
    /**
     * 异常描述
     */
    private String exceptionExplain;
    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String createTime;
    /**
     * 更新时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String updateTime;
    /**
     * 审批时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String approvalTime;
    /**
     * 作业工单号
     */
    private String operationOrder;
    /**
     * 出货申请单号
     */
    private String deliveryApplicationOrder;
    /**
     * 发货单号
     */
    private String stockDeliveryOrder;
    /**
     * 采购需求单号
     */
    private String purchaseRequestOrder;
    /**
     * 采购收料单号
     */
    private String purchaseReceiptOrder;
    /**
     * 委外订单号
     */
    private String subcontractOrder;
    /**
     * 委外订单收料单号
     */
    private String subcontractReceiptOrder;
    /**
     * 生产入库单号
     */
    private String productInOrder;
    /**
     * 采购入库单号
     */
    private String purchaseWarehousing;
    /**
     * 采购退料出库单号
     */
    private String purchaseReturnOutOrder;
    /**
     * 销售出库单号
     */
    private String addSales;
    /**
     * 销售退货入库单号
     */
    private String salesReturnInOrder;
    /**
     * 供应商编号
     */
    private String supplierCode;
    /**
     * 供应商名称
     */
    private String supplierName;


    /**
     * 送检人
     */
    private String inspectionPerson;

    /**
     * 送检单类型
     */
    private String inspectionSheetTypeName;

    /**
     * 送检单编码
     */
    private String inspectionSheetCode;

    /**
     * 工位名称
     */
    private String fname;

    /**
     * 操作人名称
     */
    private String nickname;

    /**
     * 来料呼叫类型
     */
    private String iqcType;

    /**
     * 备注
     */
    private String remark;

    /**
     * 项目编号
     */
    private String projectDefineCode;

    /**
     * 项目名称
     */
    private String projectDefineName;

    /**
     * 任务编号
     */
    private String taskCode;

    /**
     * 任务名称
     */
    private String taskName;


    /**
     * 理论寿命
     */
    private Double theoryLife;

    /**
     * 寿命单位
     */
    private String lifeUnit;

    /**
     * 寿命通知上限
     */
    private Double lifeNoticeUp;

    /**
     * 实际使用寿命
     */
    private String actualLifespan;

    /**
     * 工艺编号
     */
    private String craftCode;
    /**
     * 工艺名称
     */
    private String craftName;
    /**
     * bom编号
     */
    private String bomNum;


    private String appId;

    /**
     * 发送服务号的applicationId，dfs权限ID
     */
    @Schema(description = "发送服务号的appid，dfs权限ID")
    private String applicationId;

    private Map<String, String> urlParam;

    /**
     * 设备编号
     */
    private String deviceCode;
    /**
     * 设备名称
     */
    private String deviceName;
    /**
     * 设备负责人
     */
    private String deviceMagNickName;
    /**
     * 告警名称
     */
    private String alarmDefinitionName;
    /**
     * 告警ID
     */
    private String alarmDefinitionCode;
    /**
     * 告警级别名称
     */
    private String alarmLevelName;
    /**
     * 告警上报时间
     */
    private String alarmReportTime;
    /**
     * 告警恢复时间
     */
    private String alarmRecoveryTime;
    /**
     * 告警处理人
     */
    private String alarmDealUserNickname;

    /**
     * 告警说明
     */
    private String alarmExplain;

    /**
     * 单据对象
     */
    private Object orderObject;

    /**
     * 下方用于跳转其他小程序的链接
     */
    @Schema(description = "下方用于跳转其他小程序的链接")
    private List<AppMessageDataV2DTO> apps;

    /**
     * 关联单据编码
     */
    private String relateDocumentCode;

    /**
     * 关联单据类型
     */
    private String documentTypeName;

    /**
     * 附件名称
     */
    private String fileName;

    /**
     * 编制人
     */
    private String editorName;

    /**
     * 上传人
     */
    private String uploadUserName;

    /**
     * 上传时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String uploadTime;

    /**
     * 删除人
     */
    private String deleteUserName;

}
