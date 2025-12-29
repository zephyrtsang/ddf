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
import com.yelink.metrics.api.dto.common.MaterialType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 * 每日质量： 产线产品不良
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_quality_line_material_defect_daily")
public class MetricsQualityLineMaterialDefectDailyEntity extends Model<MetricsQualityLineMaterialDefectDailyEntity> implements MaterialType {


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

    @TableField(value = "gid")
    private Integer gid;

    @TableField(value = "gname")
    private String gname;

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
     * 不良数量
     */
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedQuantity;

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

    /**
     * 物料类型
     */
    @TableField(value = "material_type_name")
    private String materialTypeName;

    /**
     * 物料分类
     */
    @TableField(value = "material_sort_name")
    private String materialSortName;
    /**
     * 物料规格
     */
    @TableField(value = "material_standard")
    private String materialStandard;
    /**
     * 物料图号
     */
    @TableField(value = "material_drawing_number")
    private String materialDrawingNumber;
    /**
     * 物料材质
     */
    @TableField(value = "material_raw_material")
    private String materialRawMaterial;
    /**
     * 物料特征参数名称
     */
    @TableField(value = "material_sku_attr_name")
    private String materialSkuAttrName;


    public String getUniCode() {
        return this.lineId + Constant.UNDERLINE + this.materialCode + Constant.UNDERLINE + this.defectId + Constant.UNDERLINE + DateUtil.dateStr(this.recordDate);
    }
}
