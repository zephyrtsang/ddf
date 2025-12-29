package com.yelink.dfs.entity.quality;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-03-10 19:25
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_quality")
public class QualityEntity extends Model<QualityEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "quality_id", type = IdType.AUTO)
    private Integer qualityId;

    /**
     * 厂区id
     */
    @TableField(value = "area_id")
    private Integer areaId;

    /**
     * 车间id
     */
    @TableField(value = "grid_id")
    private Integer gridId;

    /**
     * 产线id
     */
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 工位id
     */
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 工单
     */
    @NotBlank(message = "工单号不允许为空")
    @TableField(value = "work_order")
    private String workOrder;

    /**
     * 不合格量
     */
    @TableField(value = "unqualified")
    private Integer unqualified;

    /**
     * 时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "time")
    private Date time;

    /**
     * 类型
     */
    @TableField(exist = false)
    private String type;

    /**
     * 工位名称
     */
    @TableField(exist = false)
    private String fName;

    /**
     * 产线名称
     */
    @TableField(exist = false)
    private String lineName;


    @Override
    public Serializable pkVal() {
        return this.qualityId;
    }

}
