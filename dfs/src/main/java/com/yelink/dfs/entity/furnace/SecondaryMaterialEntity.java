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
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-08-03 16:11
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_secondary_material")
public class SecondaryMaterialEntity extends Model<SecondaryMaterialEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 自增ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 电炉号
     */
    @TableField(value = "furnace_code")
    private String furnaceCode;

    /**
     * 化验单ID
     */
    @TableField(value = "test_id")
    private String testId;

    /**
     * 顺序
     */
    @TableField(value = "seq")
    private Integer seq;

    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 参考值
     */
    @TableField(value = "reference_value")
    private Double referenceValue;

    /**
     * 偏差值
     */
    @TableField(value = "deviation_value")
    private Double deviationValue;

    /**
     * 修正值
     */
    @TableField(value = "correction_value")
    private Double correctionValue;

    /**
     * 电子秤称重量
     */
    @TableField(value = "weigh")
    private Double weigh;

    /**
     * 炉长是否确认（true-是 false-否）
     */
    @TableField(value = "is_confirm")
    private Boolean isConfirm;

    /**
     * 是否添加辅料（true-是 false-否）
     */
    @TableField(value = "is_add")
    private Boolean isAdd;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 创建人名字
     */
    @TableField(exist = false)
    private String createByName;

    /**
     * 修改人姓名
     */
    @TableField(exist = false)
    private String updateByName;

    /**
     * 工位(区分电炉、精炼炉)
     *
     * @param
     * @return
     */
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 物料名称
     */
    @TableField(exist = false)
    private String materialName;

    /**
     * 物料规格
     */
    @TableField(exist = false)
    private String materialStandard;

    /**
     * 单位
     */
    @TableField(exist = false)
    private String materialUnit;

    /**
     * 出钢量实际值
     */
    @TableField(value = "tapping_capacity_val")
    private Double tappingCapacityVal;
    /**
     * 精炼炉环节建议添加量
     */
    @TableField(value = "proposal_val")
    private Double proposalVal;
    /**
     * 精炼炉实际添加量
     */
    @TableField(value = "refining_furnace_val")
    private Double refiningFurnaceVal;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
