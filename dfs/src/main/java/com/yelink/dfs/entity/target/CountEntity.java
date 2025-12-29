package com.yelink.dfs.entity.target;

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
 * @Description: 计数表
 * @Author: zengzhengfu
 * @Date: 2022/1/14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_count")
public class CountEntity extends Model<CountEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * eui
     */
	@TableField(value = "eui")
	private String eui;

	/**
	 * 计数
	 */
	@TableField(value = "count")
	private Double count;

    /**
     * 标记
     */
	@TableField(value = "remark")
	private String remark;

    /**
     * 创建时间
     */
	@TableField(value = "create_time")
	private Date createTime;

    /**
     * 创建时间
     */
	@TableField(exist = false)
	private Double lastCount;

    /**
     * 指标名
     */
	@TableField(exist = false)
	private String targetName;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
