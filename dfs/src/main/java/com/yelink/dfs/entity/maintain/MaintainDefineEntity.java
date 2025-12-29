package com.yelink.dfs.entity.maintain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.maintain.MaintainDefineStateEnum;
import com.yelink.dfs.entity.defect.DefectMaintainEntity;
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
 * @Date 2021-10-19 10:35
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_maintain_define")
public class MaintainDefineEntity extends Model<MaintainDefineEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "maintain_id", type = IdType.AUTO)
    private Integer maintainId;

    /**
     * 维修编号
     */
    @TableField(value = "maintain_code")
    @OpLogField(name = "维修编号", isKey = true)
    private String maintainCode;

    /**
     * 维修名称
     */
    @TableField(value = "maintain_name")
    @OpLogField(name = "维修名称")
    private String maintainName;

    /**
     * 维修类型
     */
    @TableField(value = "maintain_type")
    private String maintainType;

    /**
     * 状态
     */
    @TableField(value = "state")
    @OpLogField(name = "状态", enumClass = MaintainDefineStateEnum.class)
    private Integer state;

    /**
     * 维修描述
     */
    @TableField(value = "description")
    @OpLogField(name = "维修描述")
    private String description;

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
     * 状态
     */
    @TableField(exist = false)
    private String stateName;

    /**
     * 维修类型名称
     */
    @TableField(exist = false)
    @OpLogField(name = "维修类型名称")
    private String maintainTypeName;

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

    @TableField(exist = false)
    private Integer schemeId;

    /**
     * 备注
     */
    @TableField(exist = false)
    @OpLogField(name = "备注")
    private String maintainRemark;

    /**
     * 关联的不良定义ID列表
     */
    @TableField(exist = false)
    private List<Integer> defectIds;

    /**
     * 关联的不良维修列表
     */
    @TableField(exist = false)
    @OpLogField(name = "关联的不良维修列表")
    private List<DefectMaintainEntity> defectMaintainEntityList;

    /**
     * 不良代号字符串（逗号隔开）
     */
    @TableField(exist = false)
    @OpLogField(name = "不良代号字符串")
    private String defectCodes;

    /**
     * 不良名称字符串（逗号隔开）
     */
    @TableField(exist = false)
    @OpLogField(name = "不良名称字符串")
    private String defectNames;

    /**
     * 不良代码名称字符串（中间以“-”，数据质检以“,”隔开）
     */
    @TableField(exist = false)
    @OpLogField(name = "不良代码名称字符串")
    private String defectCodeNames;

    /**
     * 使用到的编码规则id
     *
     * @param
     * @return
     */
    @TableField(exist = false)
    private Integer numberRuleId;

    @Override
    public Serializable pkVal() {
        return this.maintainId;
    }

}
