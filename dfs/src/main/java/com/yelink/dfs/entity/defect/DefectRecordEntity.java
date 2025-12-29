package com.yelink.dfs.entity.defect;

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

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_defect_record")
public class DefectRecordEntity extends Model<DefectRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "record_id", type = IdType.AUTO)
    private Integer recordId;

    /**
     * 流水号
     */
    @TableField(value = "serial_number")
    private String serialNumber;

    /**
     * 条码号
     */
    @TableField(value = "bar_code")
    private String barCode;

    /**
     * 质检方案id
     */
    @TableField(value = "scheme_id")
    private Integer schemeId;

    /**
     * 不良id
     */
    @TableField(value = "defect_id")
    private Integer defectId;

    /**
     * 不良名称
     */
    @TableField(value = "defect_name")
    private String defectName;

    /**
     * 不良类型
     */
    @TableField(value = "defect_type")
    private String defectType;

    /**
     * 工单号
     */
    @TableField(value = "work_order")
    private String workOrder;

    /**
     * 上报工位id
     */
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 上报位置
     */
    @TableField(value = "fname")
    private String fname;

    /**
     * 备注说明
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 图片地址
     */
    @TableField(value = "pic_url")
    private String picUrl;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 不良类型
     */
    @TableField(exist = false)
    private String defectTypeName;

    /**
     * 创建人
     */
    @TableField(exist = false)
    private String createByName;


    @Override
    public Serializable pkVal() {
        return this.recordId;
    }

}
