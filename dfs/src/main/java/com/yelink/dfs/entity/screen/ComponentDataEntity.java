package com.yelink.dfs.entity.screen;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author yijx
 * @Date 2021-10-25 12:44
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_component_data")
public class ComponentDataEntity extends Model<ComponentDataEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * appId
     */
	@TableField(value = "app_id")
	private String appId;

    /**
     * 组件Id
     */
	@TableField(value = "component_id")
	private String componentId;

    /**
     * 假数据
     */
	@TableField(value = "data")
	private String data;

	/**
	 * 时间
	 */
	@TableField(value = "time")
	private String time;

	/**
	 * 创建人
	 */
	@Schema(description = "创建人")
	@TableField(value = "create_by")
	private String createBy;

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
