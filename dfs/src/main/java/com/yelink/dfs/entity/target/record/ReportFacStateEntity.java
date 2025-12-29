package com.yelink.dfs.entity.target.record;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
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
 * @Date 2021-03-26 18:33
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_report_fac_state")
public class ReportFacStateEntity extends Model<ReportFacStateEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工厂id
     */
    @TableField(value = "aid")
    private Integer aid;

    /**
     * 车间id
     */
    @TableField(value = "gid")
    private Integer gid;

    /**
     * 产线id
     */
    @TableField(value = "production_line_id")
    private Integer productionLineId;

    /**
     * 工位id
     */
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 工位名称
     */
    @TableField(value = "fname")
    private String fname;

    /**
     * 状态
     */
    @TableField(value = "state")
    private Integer state;

    /**
     * 账号
     */
    @TableField(value = "user_name")
    private String userName;

    /**
     * 上报人姓名
     */
    @TableField(value = "user_nickname")
    private String userNickname;

    /**
     * 上报时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
