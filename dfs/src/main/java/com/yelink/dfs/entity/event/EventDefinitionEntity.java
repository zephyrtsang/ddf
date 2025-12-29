package com.yelink.dfs.entity.event;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.AppendixEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author huangxiaocheng
 * @Date 2022-01-07 11:52
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_event_definition")
public class EventDefinitionEntity extends Model<EventDefinitionEntity> {

    @Schema(description = "")
	private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
	@Schema(description = "主键id")
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 事件定义id
     */
	@Schema(description = "事件定义id")
	@TableField(value = "event_definition_code")
	private String eventDefinitionCode;

    /**
     * 事件定义名称
     */
	@Schema(description = "事件定义名称")
	@TableField(value = "event_definition_name")
	private String eventDefinitionName;

    /**
     * 事件类型id
     */
	@Schema(description = "事件类型id")
	@TableField(value = "event_classify_id")
	private Integer eventClassifyId;

    /**
     * 事件类型名称
     */
	@Schema(description = "事件类型名称")
	@TableField(value = "event_classify_name")
	private String eventClassifyName;

    /**
     * 数据来源
     */
	@Schema(description = "数据来源")
	@TableField(value = "data_sources")
	private String dataSources;

    /**
     * 绑定类型（target-指标绑定，device-设备绑定 按照模型来绑定）
     */
	@Schema(description = "绑定类型（target-指标绑定，device-设备绑定 按照模型来绑定）")
	@TableField(value = "binding_type")
	private String bindingType;


	/**
	 * 数据来源名称
	 */
	@Schema(description = "数据来源名称")
	@TableField(exist = false)
	private String dataSourcesName;

	/**
	 * 事件分类字段详情
	 */
	@Schema(description = "事件分类字段详情")
	@TableField(exist = false)
	private String eventClassifyDesc;

	/**
	 * 更新人
	 */
	@Schema(description = "更新人")
	@TableField(value = "update_by")
	private String updateBy;

	@TableField(exist = false)
	private String updateByName;

	/**
	 * 创建人
	 */
	@Schema(description = "创建人")
	@TableField(value = "create_by")
	private String createBy;

	@TableField(exist = false)
	private String createByName;

	/**
	 * 更新时间
	 */
	@Schema(description = "更新时间")
	@TableField(value = "update_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date updateTime;

	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	@TableField(value = "create_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	/**
	 * 备注
	 */
	@TableField(value = "remark")
	@Schema(description = "备注")
	private String remark;

	/**
	 * 改善措施(模板)
	 */
	@TableField(value = "improvement_measure")
	@Schema(description = "改善措施(模板)")
	private String improvementMeasure;

	/**
	 * 上传附件
	 */
	@TableField(exist = false)
	private List<AppendixEntity> appendixList;

	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
