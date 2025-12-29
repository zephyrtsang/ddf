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
 * @Date 2021-10-25 12:44
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_component")
public class ComponentEntity extends Model<ComponentEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 组件位置
     */
	@TableField(value = "position")
	private String position;

    /**
     * 组件名字
     */
	@TableField(value = "name")
	private String name;

    /**
     * 大小
     */
	@TableField(value = "size")
	private String size;

    /**
     * 伸缩大小
     */
	@TableField(value = "scale_size")
	private String scaleSize;

    /**
     * 类型
     */
	@TableField(value = "type")
	private String type;

    /**
     * 创建时间
     */
	@TableField(value = "create_time")
	private Date createTime;

    /**
     * 更新时间
     */
	@TableField(value = "update_time")
	private Date updateTime;

    /**
     * 数据状态
     */
	@TableField(value = "status")
	private Integer status;
	/**
	 * 屏幕id
	 */
	@TableField(value = "screen_id")
	private Integer screenId;
	/**
	 * 层级
	 */
	@TableField(value = "z_index")
	private Integer zIndex;

	/**
	 * 产线Id
	 */
	@TableField(value = "line_id")
	private Integer lineId;

	/**
	 * 库房编码
	 */
	@TableField(value = "warehouse_code")
	private String warehouseCode;

	/**
	 * 车间id
	 */
	@TableField(value = "grid_id")
	private Integer gridId;

	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
