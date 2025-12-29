package com.yelink.dfscommon.entity.ams;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-05-10 10:31
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryApplicationMaterialEntity extends Model<DeliveryApplicationMaterialEntity> {

    /**
     * id
     */
    private Integer id;

    /**
     * 销售出货单id
     */
    private Integer deliveryApplicationId;

    /**
     * 销售出货单号
     */
    private String deliveryApplicationNum;

    /**
     * 关联的销售订单物料行ID，用于数量相关字段回显
     */
    private Integer relateOrderMaterialId;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 物料数量
     */
    private Double amount;


    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 物料字段
     */
    private MaterialEntity materialFields;

}
