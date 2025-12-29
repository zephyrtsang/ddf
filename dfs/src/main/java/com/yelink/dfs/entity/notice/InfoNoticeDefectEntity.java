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
 * 通知配置不良关联表
 * @author wuzhipan
 * @Date 2023-09-19 18:06
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_circulation_notice_defect")
public class InfoNoticeDefectEntity extends Model<InfoNoticeDefectEntity> {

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
     * 不良id
     */
    @TableField(value = "defect_id")
    private Integer defectId;

    /**
     * 不良名称
     */
    @TableField(exist = false)
    private String defectName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
