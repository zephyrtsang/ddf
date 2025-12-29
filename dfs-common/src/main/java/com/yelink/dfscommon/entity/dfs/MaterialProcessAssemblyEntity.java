package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_material_process_assembly")
public class MaterialProcessAssemblyEntity extends Model<MaterialProcessAssemblyEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @Schema(description = "ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 理论寿命
     */
    @Schema(description = "理论寿命")
    @TableField(value = "theory_life")
    private Double theoryLife;

    /**
     * 寿命单位
     */
    @Schema(description = "寿命单位")
    @TableField(value = "life_unit")
    private String lifeUnit;

    /**
     * 寿命通知上限
     */
    @Schema(description = "寿命通知上限")
    @TableField(value = "life_notice_up")
    private Double lifeNoticeUp;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
