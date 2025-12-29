package com.yelink.dfs.entity.customization;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2021-12-23 10:24
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_custom_component_config")
public class CustomComponentConfigEntity extends Model<CustomComponentConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 位置标识名
     */
	@TableField(value = "location_marker_name")
	private String locationMarkerName;

	/**
	 * 位置标识中文名
	 */
	@TableField(value = "location_marker_cname")
	private String locationMarkerCname;

    /**
     * 组件标识名
     */
	@TableField(value = "component_name")
	private String componentName;

	/**
	 * 组件标识中文名
	 */
	@TableField(value = "component_cname")
	private String componentCname;

    /**
     * 补充数据
     */
	@TableField(value = "supplementary_data")
	private String supplementaryData;

    /**
     * 备注
     */
	@TableField(value = "remark")
	private String remark;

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
	@TableField(value = "create_time")
	private Date createTime;

    /**
     * 修改时间
     */
	@TableField(value = "update_time")
	private Date updateTime;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
