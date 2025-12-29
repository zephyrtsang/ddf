package com.yelink.dfs.entity.work.calendar;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.oplog.formatter.DateFormatter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-09-24 10:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_work_calendar_down")
public class WorkCalendarDownEntity extends Model<WorkCalendarDownEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value = "down_id", type = IdType.AUTO)
	private Integer downId;

    /**
     * 实例id
     */
	@TableField(value = "instance_id")
	private Integer instanceId;

    /**
     * 实例编号
     */
	@TableField(value = "instance_code")
	@OpLogField(name = "编号")
	private String instanceCode;

    /**
     * 实例名称
     */
	@TableField(value = "instance_name")
	@OpLogField(name = "名称", isKey = true)
	private String instanceName;

    /**
     * 模型id
     */
	@TableField(value = "model_id")
	private Integer modelId;

    /**
     * 模型类型
     */
	@TableField(value = "model_type")
	@OpLogField(name = "模型类型", enumClass = ModelEnum.class)
	private String modelType;

    /**
     * 计划停产名称
     */
	@TableField(value = "name")
	@OpLogField(name = "计划停产名称")
	private String name;

    /**
     * 开始时间
     */
	@TableField(value = "start")
	@OpLogField(name = "开始时间")
	private String start;

    /**
     * 结束时间
     */
	@TableField(value = "end")
	@OpLogField(name = "结束时间")
	private String end;

    /**
     * 总时长
     */
	@TableField(value = "duration")
	@OpLogField(name = "总时长")
	private Double duration;

    /**
     * 星期
     */
	@TableField(value = "week")
	@OpLogField(name = "星期")
	private Integer week;

    /**
     * 有效期开始日期
     */
	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
	@TableField(value = "validity_start")
	@OpLogField(name = "有效期开始日期", formatter = DateFormatter.class)
	private Date validityStart;

    /**
     * 有效期结束日期
     */
	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
	@TableField(value = "validity_end")
	@OpLogField(name = "有效期结束日期", formatter = DateFormatter.class)
	private Date validityEnd;

    /**
     * 描述
     */
	@TableField(value = "description")
	@OpLogField(name = "描述")
	private String description;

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
     * 创建时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField(value = "create_time")
	private Date createTime;

    /**
     * 修改时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField(value = "update_time")
	private Date updateTime;

	/**
	 * 星期名
	 */
	@TableField(exist = false)
	@OpLogField(name = "星期名")
	private String weekName;


	@Override
	public Serializable pkVal() {
		return this.downId;
	}

}
