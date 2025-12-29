package com.yelink.dfs.entity.defect;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.constant.defect.DefectRelatedTypeEnum;
import com.yelink.dfs.constant.defect.DefectSchemeTypeEnum;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_defect_scheme_product_basic_unit_relation")
public class DefectSchemeProductBasicUnitRelationEntity extends Model<DefectSchemeProductBasicUnitRelationEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 质检方案id
     */
    @TableField(value = "scheme_id")
    private Integer schemeId;

    /**
     * 关联类型
     * {@link com.yelink.dfs.constant.defect.DefectRelatedTypeEnum}
     */
    @TableField(value = "type")
    @OpLogField(name = "关联类型", enumClass = DefectRelatedTypeEnum.class)
    private String type;

    /**
     * 生产基本单元id
     */
    @TableField(value = "product_basic_unit_id")
    private Integer productBasicUnitId;

    /**
     * 生产基本单元编码
     */
    @TableField(value = "product_basic_unit_code")
    @OpLogField(name = "生产基本单元编码")
    private String productBasicUnitCode;

    /**
     * 生产基本单元名称
     */
    @TableField(value = "product_basic_unit_name")
    @OpLogField(name = "生产基本单元名称", isKey = true)
    private String productBasicUnitName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
