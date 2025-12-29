package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author xiong
 * @Date 2022-04-06 18:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_production_inspection_plan_item")
public class ProductionInspectionPlanItemEntity extends Model<ProductionInspectionPlanItemEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 生产检查项目id
     */
	@TableField(value = "production_inspection_item_id")
	private Integer productionInspectionItemId;

    /**
     * 生产检查方案id
     */
	@TableField(value = "production_inspection_plan_id")
	private Integer productionInspectionPlanId;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
