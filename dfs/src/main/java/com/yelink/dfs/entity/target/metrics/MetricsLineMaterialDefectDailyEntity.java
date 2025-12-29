package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 * 产线物料每日不良项统计
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_line_material_defect_daily")
public class MetricsLineMaterialDefectDailyEntity extends Model<MetricsLineMaterialDefectDailyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 唯一标识
     */
    @TableField(value = "uni_code")
    private String uniCode;

    @TableField(value = "line_id")
    private Integer lineId;
    @TableField(value = "line_name")
    private String lineName;

    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料名称
     */
    @TableField(value = "material_name")
    private String materialName;


    /**
     * 不良类型编号
     */
    @TableField(value = "defect_type_code")
    private String defectTypeCode;

    /**
     * 不良类型名称
     */
    @TableField(value = "defect_type_name")
    private String defectTypeName;

    /**
     * 不良项id
     */
    @TableField(value = "defect_id")
    private Integer defectId;

    /**
     * 不良项名称
     */
    @TableField(value = "defect_name")
    private String defectName;

    /**
     * 不良项记录数量: 流水码不去重
     */
    @TableField(value = "unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRecordItemQuantity;

    /**
     * 记录日期
     */
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    public String getUniCode() {
        return  this.lineId + Constant.UNDERLINE
                + this.materialCode + Constant.UNDERLINE
                + this.defectId + Constant.UNDERLINE
                // 不良定义一定属于某个类型下, 所以类型不用做唯一区分
                + DateUtil.dateStr(this.recordDate);
    }
}
