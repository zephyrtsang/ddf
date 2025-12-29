package com.yelink.dfs.entity.notice;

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
 * @author zengzhengfu
 * @Date 2020-12-10 21:05
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_notice_record")
public class NoticeRecordEntity extends Model<NoticeRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * webSocket用户id
     */
    @TableField(value = "username")
    private String username;

    /**
     * 通知接收人账号（手机号码阿里短信、语音）（个推 客户id）（微信 key）
     */
    @TableField(value = "access_account")
    private String accessAccount;

    /**
     * 通知的内容
     */
    @TableField(value = "content")
    private String content;

    /**
     * 发送通知的时间
     */
    @TableField(value = "send_time")
    private Date sendTime;

    /**
     * 发送通知的结果
     */
    @TableField(value = "result")
    private String result;

    /**
     * 通知类型：0短信、1电话、2app推送、3websocket、4微信
     */
    @TableField(value = "type")
    private Integer type;

    /**
     * 是否成功，0-失败，1-成功
     */
    @TableField(value = "success")
    private Boolean success;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
