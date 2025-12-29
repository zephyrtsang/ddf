package com.yelink.dfs.entity.furnace;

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
import java.util.Map;

/**
 * @author huangxiaocheng
 * @Date 2021-08-03 19:21
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_laboratory_report")
public class LaboratoryReportEntity extends Model<LaboratoryReportEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 炉次编码
     */
    @TableField(value = "furnace_code")
    private String furnaceCode;

    /**
     * 工位号
     */
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 工位名称
     */
    @TableField(exist = false)
    private String facName;

    /**
     * 序列号
     */
    @TableField(value = "sequence")
    private Integer sequence;

    /**
     * 确认的化验id
     */
    @TableField(value = "affirm_number")
    private String affirmNumber;

    /**
     * 状态（1-未开始，2-冶炼中, 3-已完成）
     */
    @TableField(value = "state")
    private Integer state;

    /**
     * CreateBy
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * CreateBy
     */
    @TableField(exist = false)
    private String createByName;

    /**
     * CreateDate
     */
    @TableField(value = "create_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;

    /**
     * UpdateBy
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * UpdateDate
     */
    @TableField(value = "update_date")
    private Date updateDate;

    /**
     * 上报工位id
     */
    @TableField(value = "report_fid")
    private Integer reportFid;

    /**
     * 上报工位名称
     */
    @TableField(exist = false)
    private String reportFacName;

    /**
     * 元素成分map
     */
    @TableField(exist = false)
    private String valueType;

    /**
     * 元素成分map
     */
    @TableField(exist = false)
    private Map<String, Double> values;



    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
