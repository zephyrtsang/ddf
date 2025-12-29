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
 * 通知配置送检阶段关联表
 * @author
 * @Date 2022-05-10 18:06
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_info_notice_inspect_process")
public class InfoNoticeInspectProcessEntity extends Model<InfoNoticeInspectProcessEntity> {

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
     * 送检阶段编码
     */
    @TableField(value = "inspect_process_code")
    private String inspectProcessCode;

    /**
     * 送检阶段名称
     */
    @TableField(value = "inspect_process_name")
    private String inspectProcessName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
