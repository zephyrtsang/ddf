package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.dfs.EnabledEnum;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
@TableName("sys_post")
public class SysPostEntity extends Model<SysPostEntity> {

	private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
	@Schema(description = "主键ID")
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 岗位编码
     */
	@Schema(description = "岗位编码")
	@TableField(value = "post_code")
	@OpLogField(name = "岗位编码", isKey = true)
	private String postCode;

    /**
     * 岗位名称
     */
	@Schema(description = "岗位名称")
	@TableField(value = "post_name")
	@NotBlank(message = "岗位名称不能为空")
	@OpLogField(name = "岗位名称")
	private String postName;

    /**
     * 岗位等级
     */
	@Schema(description = "岗位等级")
	@TableField(value = "post_level")
	@NotBlank(message = "岗位等级不能为空")
	@OpLogField(name = "岗位等级")
	private String postLevel;

	/**
	 * 兼容等级
	 */
	@Schema(description = "兼容等级")
	@TableField(value = "relate_level")
	private String relateLevel;

	/**
	 * 兼容等级名称
	 */
	@Schema(description = "兼容等级名称")
	@TableField(value = "relate_level_name")
	@OpLogField(name = "兼容等级")
	private String relateLevelName;

	/**
	 * 岗位状态 enable，disable
	 */
	@Schema(description = "岗位状态 enable，disable")
	@TableField(value = "status")
	@OpLogField(name = "岗位状态", enumClass = EnabledEnum.class)
	private String status;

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
	 * 子节点对象
	 */
	@Schema(description = "子节点对象")
	@TableField(exist = false)
	private List<SysPostEntity> children;

	/**
	 * 组员名称
	 */
	@Schema(description = "组员名称")
	@TableField(exist = false)
	private String postMemberNames;

	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
