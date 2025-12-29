package com.yelink.dfs.entity.event;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.event.dto.EventClassifyDescDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author huangxiaocheng
 * @Date 2022-01-07 11:52
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_event_classify")
public class EventClassifyEntity extends Model<EventClassifyEntity> {

    @Schema(description = "")
	private static final long serialVersionUID = 1L;

    /**
     * Id
     */
	@Schema(description = "Id")
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 事件类型编号
     */
	@Schema(description = "事件类型编号")
	@TableField(value = "event_classify_code")
	private String eventClassifyCode;

    /**
     * 事件类型名称
     */
	@Schema(description = "事件类型名称")
	@TableField(value = "event_classify_name")
	private String eventClassifyName;

    /**
     * 事件分类字段详情
     */
	@Schema(description = "事件分类字段详情")
	@TableField(value = "event_classify_desc")
	private String eventClassifyDesc;

    /**
     * 数据来源 system-内置数据 -manual-手动新增
     */
	@Schema(description = "数据来源 system-内置数据 -manual-手动新增")
	@TableField(value = "data_sources")
	private String dataSources;

	/**
	 * 备注
	 */
	@TableField(value = "remark")
	@Schema(description = "备注")
	private String remark;

	/**
	 * 数据来源中文名
	 */
	@Schema(description = "数据来源中文名")
	@TableField(exist = false)
	private String dataSourcesName;

	/**
	 * 详细信息包含信息
	 */
	@Schema(description = "详细信息包含信息")
	@TableField(exist = false)
	private List<String> eventClassifyDescTitleList;

	/**
	 * 表头信息
	 */
	@Schema(description = "表头信息")
	@TableField(exist = false)
	private List<EventClassifyDescDTO> eventClassifyDescDateList;

	/**
	 * 更新人
	 */
	@Schema(description = "更新人")
	@TableField(value = "update_by")
	private String updateBy;

	/**
	 * 创建人
	 */
	@Schema(description = "创建人")
	@TableField(value = "create_by")
	private String createBy;

	@TableField(exist = false)
	private String updateByName;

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


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
