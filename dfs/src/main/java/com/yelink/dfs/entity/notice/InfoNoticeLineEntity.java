package com.yelink.dfs.entity.notice;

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
 * 通知配置产线关联表
 * @author
 * @Date 2022-05-10 18:06
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_circulation_notice_line")
public class InfoNoticeLineEntity extends Model<InfoNoticeLineEntity> {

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
     * 产线id
     */
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 产线名称
     */
    @TableField(value = "line_name")
    private String lineName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
