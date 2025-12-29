package com.yelink.dfs.entity.defect;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.defect.vo.SchemeDefectTypeSortElementVO;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_defect_scheme")
public class DefectSchemeEntity extends Model<DefectSchemeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "scheme_id", type = IdType.AUTO)
    private Integer schemeId;
//
//    /**
//     * 方案编号
//     */
//    @TableField(value = "scheme_code")
//    private String schemeCode;

    /**
     * 方案名称
     */
    @TableField(value = "scheme_name")
    @OpLogField(name = "方案名称", isKey = true)
    private String schemeName;

    /**
     * 质检类型
     */
    @TableField(value = "scheme_type")
    private String schemeType;

    /**
     * 关联类型
     */
    @TableField(value = "type")
    private String type;

    /**
     * 状态
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    private String remark;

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
     * 质检类型
     */
    @TableField(exist = false)
    @OpLogField(name = "质检类型")
    private String schemeTypeName;

    /**
     * 关联类型
     */
    @TableField(exist = false)
    @OpLogField(name = "关联类型")
    private String typeName;

    /**
     * 状态
     */
    @TableField(exist = false)
    @OpLogField(name = "状态")
    private String statusName;


    /**
     * 创建人
     */
    @TableField(exist = false)
    private String createByName;

    /**
     * 修改人
     */
    @TableField(exist = false)
    private String updateByName;

    /**
     * 方案的不良定义列表
     */
    @TableField(exist = false)
    @OpLogField(name = "方案的不良定义列表")
    private List<DefectDefineEntity> defineEntities;

    /**
     * 合格检查 0-否 1-是
     */
    @TableField(value = "qualified_check")
    @OpLogField(name = "合格检查")
    private Boolean qualifiedCheck;

    /**
     * 不良类型排序列表
     */
    @TableField(exist = false)
    @OpLogField(name = "不良类型排序列表")
    private List<SchemeDefectTypeSortElementVO> sortList;

    /**
     * 关联的生产基本单元列表
     */
    @TableField(exist = false)
    @OpLogField(name = "关联的生产基本单元列表")
    private List<DefectSchemeProductBasicUnitRelationEntity> productBasicUnitRelationEntities;

    @Override
    public Serializable pkVal() {
        return this.schemeId;
    }

}
