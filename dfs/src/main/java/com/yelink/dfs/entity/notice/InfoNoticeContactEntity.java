package com.yelink.dfs.entity.notice;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.constant.notice.NoticeContactTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 通知配置联系人关联表
 * @author
 * @Date 2022-05-10 18:06
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_circulation_notice_contact")
public class InfoNoticeContactEntity extends Model<InfoNoticeContactEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 流转通知设置id
     */
    @TableField(value = "config_id")
    private Integer configId;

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

    /**
     * 类型： receive--接收通知方 send--发送通知方
     * {@link NoticeContactTypeEnum}
     */
    @TableField(value = "type")
    private String type;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
