package com.yelink.dfs.entity.manufacture;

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
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-03-31 19:12
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_fac_work_order")
public class FacWorkOrderEntity extends Model<FacWorkOrderEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工位id
     */
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 工单号
     */
    @TableField(value = "work_order")
    private String workOrder;

    /**
     * 工序集合，逗号隔开
     */
    @TableField(value = "procedures")
    private String procedures;

    /**
     * 开始时间
     */
    @TableField(value = "start_time")
    private Date startTime;

    /**
     * 完成时间
     */
    @TableField(value = "finish_time")
    private Date finishTime;

    /**
     * 是否完成 0-否 1-是
     */
    @TableField(value = "finish")
    private Integer finish;

    /**
     * 是否正在执行该工单 0-否 1-是
     */
    @TableField(value = "working")
    private Integer working;

    /**
     * 是否最后一道工序 0-否 1-是
     */
    @TableField(value = "last_procedure")
    private Integer lastProcedure;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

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
