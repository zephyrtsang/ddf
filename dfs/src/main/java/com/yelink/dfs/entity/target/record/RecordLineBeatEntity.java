package com.yelink.dfs.entity.target.record;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-09-08 20:11
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_line_beat")
public class RecordLineBeatEntity extends Model<RecordLineBeatEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 记录id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 产线id
     */
	@TableField(value = "line_id")
	private Integer lineId;

    /**
     * 5分钟节拍
     */
	@TableField(value = "beat_5min")
	private Double beat5min;

    /**
     * 10分钟节拍
     */
	@TableField(value = "beat_10min")
	private Double beat10min;

    /**
     * 60分钟节拍
     */
	@TableField(value = "beat_60min")
	private Double beat60min;

    /**
     * 时间
     */
	@TableField(value = "time")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date time;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
