package com.yelink.dfs.entity.alarm;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-03-06 17:31
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "alarmNoticeServiceImpl", method = "detail", param = "id")
@TableName("dfs_alarm_notice")
public class AlarmNoticeEntity extends Model<AlarmNoticeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "告警通知id")
    @OpLogField(name = "告警通知id", isKey = true)
    private Integer id;

    /**
     * 告警级别 1-轻微告警 2-一般告警 3-严重告警
     */
    @TableField(value = "alarm_level")
    @Schema(description = "告警级别")
    private Integer alarmLevel;

    /**
     * 告警级别 1-轻微告警 2-一般告警 3-严重告警
     */
    @TableField(value = "alarm_level_name")
    @Schema(description = "告警级别名称")
    // @LogTag(name = "告警级别")
    @OpLogField(name = "告警级别")
    private String alarmLevelName;
    /**
     * 负责人真实姓名
     */
    @TableField(exist = false)
    // @LogTag(name = "通知人员")
    @OpLogField(name = "通知人员")
    @Schema(description = "负责人真实姓名")
    private String nickName;
    /**
     * 通知人员
     */
    @TableField(value = "user_id")
    @Schema(description = "通知人员")
    private String userId;

    /**
     * 通知类型：0短信、1电话、2app推送、3websocket、4微信
     */
    @TableField(value = "type")
    @Schema(description = "通知类型")
    private String type;
    /**
     * 通知方式
     */
    @TableField(exist = false)
    // @LogTag(name = "通知类型")
    @OpLogField(name = "通知类型")
    @Schema(description = "通知方式")
    private String noticeName;

    /**
     * 更新人
     */
    @TableField(value = "create_by")
    @Schema(description = "更新人")
    private String createBy;

    /**
     * 创建人
     */
    @TableField(value = "update_by")
    @Schema(description = "创建人")
    private String updateBy;

    /**
     * 更新时间
     */
    @TableField(value = "create_time")
    @Schema(description = "更新时间")
    private Date createTime;

    /**
     * 修改时间
     */
    @TableField(value = "update_time")
    @Schema(description = "创建时间")
    private Date updateTime;
    /**
     * 告警等级升级时长
     */
    @TableField(value = "upgrade_duration")
    @Schema(description = "告警等级升级时长")
    private Integer upgradeDuration;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
