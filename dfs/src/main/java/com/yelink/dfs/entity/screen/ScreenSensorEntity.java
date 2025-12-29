package com.yelink.dfs.entity.screen;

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
 * @author yijx
 * @Date 2021-10-27 16:06
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_screen_sensor")
public class ScreenSensorEntity extends Model<ScreenSensorEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 关联大屏设备mac
     */
	@TableField(value = "mac")
	private String mac;

    /**
     * 大屏id
     */
	@TableField(value = "screen_id")
	private Integer screenId;

    /**
     * 创建时间
     */
	@TableField(value = "create_time")
	private Date createTime;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
