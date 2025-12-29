package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfscommon.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * sku信息表
 *
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_sku")
public class SkuEntity extends Model<SkuEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * skuId
     */
    @Schema(description = "skuId")
    @TableId(value = "sku_id", type = IdType.AUTO)
    private Integer skuId;

    /**
     * skuCode
     */
    @Schema(description = "skuCode")
    @TableField(value = "sku_code")
    private String skuCode;

    /**
     * skuName
     */
    @Schema(description = "skuName")
    @TableField(value = "sku_name")
    private String skuName;

    public Integer getSkuId(){
        if (skuId == null) {
            return Constants.SKU_ID_DEFAULT_VAL;
        }
        return skuId;
    }

    @Override
    public Serializable pkVal() {
        return this.skuId;
    }

}
