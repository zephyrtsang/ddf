package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-04-14 11:27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_take_out_application_material")
public class TakeOutApplicationMaterialEntity extends Model<TakeOutApplicationMaterialEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 生产领料单id
     */
    @TableField(value = "take_out_application_id")
    private Integer takeOutApplicationId;

    /**
     * 生产领料单编号
     */
    @TableField(value = "take_out_application_num")
    private String takeOutApplicationNum;

    /**
     * 物料编码
     */
    @TableField(value = "code")
    private String code;

    /**
     * 参考数量（工单所需成品数*所需物料数量）
     */
    @TableField(value = "reference_num")
    private Double referenceNum;

    /**
     * 物料实际数量（用户输入）
     */
    @TableField(value = "actual_num")
    private Double actualNum;

    /**
     * 实际数量（用户输入）
     */
    @TableField(value = "plan_num")
    private Double planNum;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public interface Insert {
    }

    public interface Update {
    }

}
