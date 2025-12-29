package com.yelink.dfs.entity.defect;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.defect.DefectDefineStateEnum;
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
@TableName("dfs_defect_define")
public class DefectDefineEntity extends Model<DefectDefineEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value = "defect_id", type = IdType.AUTO)
	private Integer defectId;

    /**
     * 不良编号
     */
	@TableField(value = "defect_code")
	@OpLogField(name = "不良代号", isKey = true)
	private String defectCode;

    /**
     * 不良名称
     */
	@TableField(value = "defect_name")
	@OpLogField(name = "不良名称")
	private String defectName;

    /**
     * 不良类型
     */
	@TableField(value = "defect_type")
	private String defectType;

	/**
     * 状态
     */
	@TableField(value = "state")
	@OpLogField(name = "状态", enumClass = DefectDefineStateEnum.class)
	private Integer state;

    /**
     * 不良描述
     */
	@TableField(value = "description")
	@OpLogField(name = "不良描述")
	private String description;

	/**
	 * 涉及缺陷,多个逗号分割
	 *
	 * {@link com.yelink.dfscommon.constant.dfs.defect.DefectEnum}
	 */
	@TableField(value = "involve_defects")
	private String involveDefects;
	/**
	 * 状态
	 */
	@TableField(exist = false)
	@OpLogField(name = "涉及缺陷")
	private String involveDefectNames;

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
	 * 不良类型
	 */
	@TableField(exist = false)
	@OpLogField(name = "不良类型")
	private String defectTypeName;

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
	 * 方案id
	 */
	@TableField(exist = false)
	private Integer schemeId;

	/**
	 * 备注
	 */
	@TableField(exist = false)
	@OpLogField(name = "备注")
	private String schemeRemark;

	/**
	 * 关联的维修类型ID列表
	 */
	@TableField(exist = false)
	private List<Integer> maintainIds;

	/**
	 * 关联的不良维修列表
	 */
	@TableField(exist = false)
	@OpLogField(name = "关联的不良维修列表")
	private List<DefectMaintainEntity> defectMaintainEntityList;

	/**
	 * 维修代号字符串（逗号隔开）
	 */
	@TableField(exist = false)
	@OpLogField(name = "维修代号字符串（逗号隔开）")
	private String maintainCodes;

	/**
	 * 维修名称字符串（逗号隔开）
	 */
	@TableField(exist = false)
	@OpLogField(name = "维修名称字符串（逗号隔开）")
	private String maintainNames;

    /**
     * 维修代码名称字符串（中间以“-”，数据质检以“,”隔开）
     */
    @TableField(exist = false)
    @OpLogField(name = "维修代码名称字符串（中间以“-”，数据质检以“,”隔开）")
    private String maintainCodeNames;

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
		return this.defectId;
	}

}
