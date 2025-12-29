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
 * @author huangxiaocheng
 * @Date 2021-06-22 19:47
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_yzj_special_target")
public class RecordYzjSpecialTargetEntity extends Model<RecordYzjSpecialTargetEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 指标名
     */
    @TableField(value = "target_name")
    private String targetName;

    /**
     * 批次号
     */
    @TableField(value = "batch")
    private String batch;

    /**
     * 批次名字
     */
    @TableField(value = "batch_name")
    private String batchName;

    /**
     * 指标值
     */
    @TableField(value = "value")
    private Double value;

    /**
     * 记录时间
     */
    @TableField(value = "time")
    private Date time;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
