package com.yelink.dfs.entity.maintain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.defect.dto.FacDTO;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.defect.vo.SchemeDefectTypeSortElementVO;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-10-19 10:35
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_maintain_scheme")
public class MaintainSchemeEntity extends Model<MaintainSchemeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "scheme_id", type = IdType.AUTO)
    private Integer schemeId;

    /**
     * 方案编号
     */
    @TableField(value = "scheme_code")
    private String schemeCode;

    /**
     * 方案名称
     */
    @TableField(value = "scheme_name")
    @OpLogField(name = "维修方案名称", isKey = true)
    private String schemeName;

    /**
     * 维修类型
     */
    @TableField(value = "scheme_type")
    private String schemeType;

    /**
     * 关联类型
     */
    @TableField(value = "type")
    private String type;

    /**
     * 故障类型
     */
    @TableField(value = "fault_type")
    private String faultType;

    /**
     * 状态
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @OpLogField(name = "维修方案备注")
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
    @OpLogField(name = "维修方案状态")
    private String statusName;

    /**
     * 维修类型
     */
    @TableField(exist = false)
    @OpLogField(name = "维修方案维修类型")
    private String schemeTypeName;

    /**
     * 关联类型
     */
    @TableField(exist = false)
    @OpLogField(name = "维修方案关联类型")
    private String typeName;

    /**
     * 故障类型
     */
    @TableField(exist = false)
    @OpLogField(name = "维修方案故障类型")
    private String faultTypeName;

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
     * 维修方案的定义列表
     */
    @TableField(exist = false)
    @OpLogField(name = "维修方案定义列表")
    private List<MaintainDefineEntity> defineEntities;

    /**
     * 故障工位列表
     */
    @TableField(exist = false)
    @OpLogField(name = "维修方案故障工位列表")
    private List<FacDTO> facDTOS;

    /**
     * 故障类型列表
     */
    @TableField(exist = false)
    @OpLogField(name = "维修方案故障类型列表")
    private List<TypeEnumDTO> faultTypes;

    /**
     * 不良类型排序列表
     */
    @TableField(exist = false)
    @OpLogField(name = "维修方案不良类型排序列表")
    private List<SchemeDefectTypeSortElementVO> sortList;

    @Override
    public Serializable pkVal() {
        return this.schemeId;
    }

}
