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

/**
 * @author xiong
 * @Date 2022-04-06 18:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_production_inspection_item")
public class ProductionInspectionItemEntity extends Model<ProductionInspectionItemEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 生产检查项目编号
     */
	@TableField(value = "production_inspection_item_code")
	private String productionInspectionItemCode;

    /**
     * 生产检查项目名称
     */
	@TableField(value = "production_inspection_item_name")
	private String productionInspectionItemName;

    /**
     * 生产检查项目组id
     */
	@TableField(value = "production_inspection_project_team_id")
	private Integer productionInspectionProjectTeamId;
    /**
     * 生产检查项目组编码
     */
	@TableField(exist = false)
	private String productionInspectionProjectTeamCode;

    /**
     * 生产检查项目组名称
     */
	@TableField(value = "production_inspection_project_team_name")
	private String productionInspectionProjectTeamName;

    /**
     * 检查标准名称
     */
	@TableField(value = "inspection_standard_name")
	private String inspectionStandardName;

    /**
     * 检查内容
     */
	@TableField(value = "inspection_contents")
	private String inspectionContents;

    /**
     * 参考值
     */
	@TableField(value = "reference_value")
	private String referenceValue;

    /**
     * 检查知识库
     */
	@TableField(value = "knowledge_base")
	private String knowledgeBase;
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
	@TableField(value = "create_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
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


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
