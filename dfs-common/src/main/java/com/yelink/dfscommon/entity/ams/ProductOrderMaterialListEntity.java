package com.yelink.dfscommon.entity.ams;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderMaterialListMaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-12-20 20:01
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderMaterialListEntity extends Model<ProductOrderMaterialListEntity> {

    /**
     * 生产订单用料清单id
     */
    private Integer materialListId;

    /**
     * 生产订单用料清单编号
     */
    private String materialListCode;

    /**
     * 生产订单用料清单状态（1-创建 2-生效 3-完成 4-关闭 5-取消）
     */
    private Integer state;

    /**
     * 状态名称
     */
    private String stateName;

    /**
     * 关联单据类型
     */
    private String relateType;

    /**
     * 关联单据类型
     */
    private String relateTypeName;

    /**
     * 关联单据编号
     */
    private String relateNumber;

    /**
     * 关联单据物料编码
     */
    private String relateMaterialCode;

    /**
     * 关联单据数量
     */
    private Double relateQuantity;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建人名字
     */
    private String createName;
    /**
     * 修改人
     */
    private String updateBy;

    /**
     * 修改人名字
     */
    private String updateName;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 修改时间
     */
    private Date updateTime;

    /**
     * 实际审批人
     */
    private String approver;

    /**
     * 批准人名字
     */
    private String approverName;

    /**
     * 实际审批人
     */
    private String actualApprover;

    /**
     * 实际审批人名字
     */
    private String actualApproverName;

    /**
     * 审批状态
     */
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    private String approvalStatusName;

    /**
     * 审批建议
     */
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    private Date approvalTime;

    /**
     * 关联的物料列表
     */
    private List<ProductOrderMaterialListMaterialEntity> relatedMaterialList;

    /**
     * 关联的物料
     */
    private ProductOrderMaterialListMaterialEntity relatedMaterial;

    /**
     * 关联单据特征参数skuId
     */
    private Integer relateSkuId;

}
