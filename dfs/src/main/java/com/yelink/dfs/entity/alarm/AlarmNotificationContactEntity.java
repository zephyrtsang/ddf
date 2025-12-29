package com.yelink.dfs.entity.alarm;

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

/**
 * @author yangyang
 * @Date 2021-11-02 19:23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_alarm_notification_contact")
public class AlarmNotificationContactEntity extends Model<AlarmNotificationContactEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 告警通知设置id
     */
    @TableField(value = "alarm_notice_id")
    private Integer alarmNoticeId;
    
    /**
     * 用户账号
     */
    @TableField(value = "user_id")
    private Integer userId;
    
    /**
     * 用户账号
     */
    @TableField(value = "user_name")
    private String userName;
    
    /**
     * 用户名称
     */
    @TableField(value = "nick_name")
    private String nickName;



    @Override
    public Serializable pkVal() {
        return this.id;
    }


}
