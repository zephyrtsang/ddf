package com.yelink.dfs.entity.notice;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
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
 * @Date 2020-12-10 21:05
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_location_machine_web_socket_history")
public class LocationMachineWebSocketHistoryEntity extends Model<LocationMachineWebSocketHistoryEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 主题
     */
    @Schema(description = "主题")
    @TableField(value = "topic")
    private String topic;

    /**
     * 标识
     */
    @Schema(description = "标识")
    @TableField(value = "tag")
    private String tag;


    /**
     * 内容
     */
    @Schema(description = "内容")
    @TableField(value = "content")
    private String content;

    /**
     * 通知人员
     */
    @Schema(description = "通知人员")
    @TableField(value = "users")
    private String users;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
