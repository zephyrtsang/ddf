package com.yelink.dfs.entity.target;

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
import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2021-09-16 16:39
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_alarm_model")
public class AlarmModelEntity extends Model<AlarmModelEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 告警指标模型关联主键
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;



    /**
     * 模型id
     */
	@TableField(value = "model_id")
	private Integer modelId;

	/**
	 * 告警定义id
	 */
	@TableField(value = "alarm_definition_code")
	private String alarmDefinitionCode;


    /**
     * 更新时间
     */
	@TableField(value = "create_time")
	private Date createTime;

    /**
     * 创建时间
     */
	@TableField(value = "update_time")
	private Date updateTime;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
