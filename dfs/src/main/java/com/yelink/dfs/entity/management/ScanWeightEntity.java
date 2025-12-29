package com.yelink.dfs.entity.management;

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
 * @author zhuangweiqin
 * @Date 2022-03-04 22:37
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_scan_weight")
public class ScanWeightEntity extends Model<ScanWeightEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 批号
     */
	@TableField(value = "bar_code")
	private String barCode;

    /**
     * 扫码器eui
     */
	@TableField(value = "scanner_eui")
	private String scannerEui;

    /**
     * 扫描时间
     */
	@TableField(value = "scan_time")
	private Date scanTime;

    /**
     * 重量
     */
	@TableField(value = "weight")
	private String weight;

    /**
     * 重量单位
     */
	@TableField(value = "unit")
	private String unit;

    /**
     * 称重器eui
     */
	@TableField(value = "weighing_eui")
	private String weighingEui;

    /**
     * 称重时间
     */
	@TableField(value = "weighing_time")
	private Date weighingTime;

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
