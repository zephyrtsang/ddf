package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_team")
public class SysTeamEntity extends Model<SysTeamEntity> {

	private static final long serialVersionUID = 1L;

    /**
     * 班组ID
     */
	@Schema(description = "班组ID")
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 班组类型 1-仓管，2-生管，3-生产，4-质检，5-维修，6-设备维护
     */
	@Schema(description = "班组类型 1-仓管，2-生管，3-生产，4-质检，5-维修，6-设备维护")
	@TableField(value = "team_type")
	@NotNull(message = "班组类型不能为空")
	@OpLogField(name = "班组类型")
	private Integer teamType;

    /**
     * 班组编号
     */
	@Schema(description = "班组编号")
	@TableField(value = "team_code")
	@OpLogField(name = "班组编号")
	private String teamCode;

    /**
     * 班组名称
     */
	@Schema(description = "班组名称")
	@TableField(value = "team_name")
	@NotBlank(message = "班组名称不能为空")
	@OpLogField(name = "班组名称", isKey = true)
	private String teamName;

    /**
     * 备注
     */
	@Schema(description = "备注")
	@TableField(value = "remark")
	@OpLogField(name = "备注")
	private String remark;

    /**
     * 创建人
     */
	@Schema(description = "创建人")
	@TableField(value = "create_by")
	private String createBy;

    /**
     * 修改人
     */
	@Schema(description = "修改人")
	@TableField(value = "update_by")
	private String updateBy;

    /**
     * 创建时间
     */
	@Schema(description = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField(value = "create_time")
	private Date createTime;

    /**
     * 修改时间
     */
	@Schema(description = "修改时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField(value = "update_time")
	private Date updateTime;

	/**
	 * 组员名称，逗号分割
	 */
	@Schema(description = "组员名称")
	@TableField(exist = false)
	@OpLogField(name = "组员名称")
	private String teamMemberNames;

	/**
	 * 班组类型名称
	 */
	@Schema(description = "班组类型名称")
	@TableField(exist = false)
	@OpLogField(name = "班组类型")
	private String teamTypeName;

	/**
	 * 班组长真实姓名
	 */
	@Schema(description = "班组长真实姓名")
	@TableField(exist = false)
	@OpLogField(name = "班组长")
	private String leaderNickName;

	/**
	 * 班组长联系电话
	 */
	@Schema(description = "班组长联系电话")
	@TableField(exist = false)
	@OpLogField(name = "班组长联系电话")
	private String leaderPhone;

	/**
	 * 班组长账号
	 */
	@Schema(description = "班组长账号")
	@TableField(value = "leader_name")
	@OpLogField(name = "班组长账号")
	private String leaderName;

	/**
	 * 是否支持维修
	 */
	@Schema(description = "是否支持维修")
	@TableField(value = "is_scheme")
	@OpLogField(name = "是否支持维修")
	private Boolean isScheme;

	/**
	 * 维修方案id
	 */
	@Schema(description = "维修方案id")
	@TableField(value = "scheme_id")
	private Integer schemeId;

	@Schema(description = "维修方案名称")
	@TableField(exist = false)
	@OpLogField(name = "维修方案名称")
	private String schemeName;


	/**
	 * 工作中心ids
	 */
	@Schema(description = "工作中心ids")
	@TableField(exist = false)
	private String workCenterIds;

	/**
	 * 工作中心名称
	 */
	@Schema(description = "工作中心名称")
	@TableField(exist = false)
	@OpLogField(name = "工作中心名称")
	private String workCenterNames;

	/**
	 * 新增关联的工作中心
	 */
	@Schema(description = "新增关联的工作中心")
	@TableField(exist = false)
	private List<Integer> addWorkCenterIds;

	/**
	 * 删除关联的工作中心
	 */
	@Schema(description = "删除关联的工作中心")
	@TableField(exist = false)
	private List<Integer> deleteWorkCenterIds;

	/**
	 * 组员信息
	 */
	@Schema(description = "组员信息")
	@TableField(exist = false)
	@OpLogField(name = "绑定的组员")
	private List<SysTeamUserEntity> teamUserEntities;

	/**
	 * 是否为权限隔离的生产基本单元
	 */
	@Schema(description = "是否为权限隔离的生产基本单元")
	@TableField(exist = false)
	private Boolean isIsolateProductBasicUnit;

	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
