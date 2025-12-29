package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2022-04-06 18:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_production_inspection_plan")
public class ProductionInspectionPlanEntity extends Model<ProductionInspectionPlanEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 生产检查方案编码
     */
	@TableField(value = "production_inspection_plan_code")
	private String productionInspectionPlanCode;

    /**
     * 生产检查方案名称
     */
	@TableField(value = "production_inspection_plan_name")
	private String productionInspectionPlanName;

    /**
     * 状态
     */
	@TableField(value = "state")
	private Integer state;

    /**
     * 备注
     */
	@TableField(value = "remark")
	private String remark;

    /**
     * 创建时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField(value = "create_time")
	private Date createTime;

    /**
     * 更新时间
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
     * 更新人
     */
	@TableField(value = "update_by")
	private String updateBy;
	/**
	 * 状态
	 */
	@TableField(exist = false)
	private String stateName;
	/**
	 * 创建人
	 */
	@TableField(exist = false)
	private String createByName;
	/**
	 * 更新人
	 */
	@TableField(exist = false)
	private String updateByName;
	/**
	 **生产检查项目ids
	 */
	@TableField(exist = false)
	private List<Integer> productionInspectionItemIds;
	/**
	 **生产检查项目列表
	 */
	@TableField(exist = false)
	private List<ProductionInspectionItemEntity> itemEntities;

	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
