package com.yelink.dfs.entity.furnace;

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
 * @Date 2021-08-04 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_laboratory_report_specimen")
public class LaboratoryReportSpecimenEntity extends Model<LaboratoryReportSpecimenEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 化验编号
     */
	@TableField(value = "number")
	private String number;

    /**
     * 0-使用中，1-弃用
     */
	@TableField(value = "state")
	private Integer state;

    /**
     * Time
     */
	@TableField(value = "time")
	private Date time;

	/**
	 * 化验员
	 */
	@TableField(value = "laboratory_name")
	private String laboratoryName;

	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
