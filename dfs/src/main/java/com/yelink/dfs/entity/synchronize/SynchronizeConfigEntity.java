package com.yelink.dfs.entity.synchronize;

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
 * @Date 2021-08-25 22:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_synchronize_config")
public class SynchronizeConfigEntity extends Model<SynchronizeConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 服务地址
     */
    @TableField(value = "url")
    private String url;

    /**
     * 帐套Id
     */
    @TableField(value = "dbId")
    private String dbId;

    /**
     * 用户名
     */
    @TableField(value = "user")
    private String user;

    /**
     * 密码
     */
    @TableField(value = "password")
    private String password;

    /**
     * 语言
     */
    @TableField(value = "lang")
    private String lang;

    /**
     * cron表达式
     */
    @TableField(value = "time_cron")
    private String timeCron;

    /**
     * 是否下发
     */
    @TableField(value = "is_syn")
    private Boolean isSyn;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private Date updateTime;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
