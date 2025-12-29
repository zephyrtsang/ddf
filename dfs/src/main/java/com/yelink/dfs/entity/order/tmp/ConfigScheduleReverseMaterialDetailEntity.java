package com.yelink.dfs.entity.order.tmp;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuang
 * @Date 2022-02-22 15:08
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_config_schedule_reverse_material_detail")
public class ConfigScheduleReverseMaterialDetailEntity extends Model<ConfigScheduleReverseMaterialDetailEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 列名
     */
	@TableField(value = "column_name")
	private String columnName;

    /**
     * 物料类型名称
     */
	@TableField(value = "material_type_name")
	private String materialTypeName;

    /**
     * 物料名称规则
     */
	@TableField(value = "material_name_match_rule")
	private String materialNameMatchRule;

    /**
     * 物料名称值
     */
	@TableField(value = "material_name_match_val")
	private String materialNameMatchVal;

    /**
     * 物料规格规则
     */
	@TableField(value = "material_standard_match_rule")
	private String materialStandardMatchRule;

    /**
     * 物料规则名称
     */
	@TableField(value = "material_standard_match_val")
	private String materialStandardMatchVal;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
