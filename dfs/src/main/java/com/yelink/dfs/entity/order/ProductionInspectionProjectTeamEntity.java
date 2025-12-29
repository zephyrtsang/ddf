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
@TableName("dfs_production_inspection_project_team")
public class ProductionInspectionProjectTeamEntity extends Model<ProductionInspectionProjectTeamEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 生产检查项目组名称
     */
	@TableField(value = "production_inspection_project_team_name")
	private String productionInspectionProjectTeamName;

    /**
     * 生产检查项目组编号
     */
	@TableField(value = "production_inspection_project_team_code")
	private String productionInspectionProjectTeamCode;

    /**
     * 更新人
     */
	@TableField(value = "update_by")
	private String updateBy;

    /**
     * 创建人
     */
	@TableField(value = "create_by")
	private String createBy;

    /**
     * 更新时间
     */
	@TableField(value = "update_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date updateTime;

    /**
     * 创建时间
     */
	@TableField(value = "create_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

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
