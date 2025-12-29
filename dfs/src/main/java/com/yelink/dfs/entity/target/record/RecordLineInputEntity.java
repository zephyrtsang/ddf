package com.yelink.dfs.entity.target.record;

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
 * @author xiong
 * @Date 2021-10-19 14:23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_line_input")
public class RecordLineInputEntity extends Model<RecordLineInputEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 记录id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 产线id
     */
	@TableField(value = "production_line_id")
	private Integer productionLineId;

    /**
     * 投入数
     */
	@TableField(value = "input")
	private Integer input;

    /**
     * 时间
     */
	@TableField(value = "time")
	private Date time;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
