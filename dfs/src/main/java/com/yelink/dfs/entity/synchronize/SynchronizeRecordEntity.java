package com.yelink.dfs.entity.synchronize;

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

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2021-08-25 22:05
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_synchronize_record")
public class SynchronizeRecordEntity extends Model<SynchronizeRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 表字段
     */
    @TableField(value = "ename")
    private String ename;

    /**
     * 表名
     */
    @TableField(value = "model_name")
    private String modelName;

    /**
     * 描述
     */
    @TableField(value = "des")
    private String des;

    /**
     * 是否成功
     */
    @TableField(value = "is_success")
    private Boolean isSuccess;

    /**
     * 同步时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "time")
    private Date time;

    /**
     * 同步数据
     */
    @TableField(value = "data")
    private String data;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
