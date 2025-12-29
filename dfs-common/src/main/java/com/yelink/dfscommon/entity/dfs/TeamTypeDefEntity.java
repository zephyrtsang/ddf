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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_team_type_def")
public class TeamTypeDefEntity extends Model<TeamTypeDefEntity> {

	private static final long serialVersionUID = 1L;

    /**
     * 班组类型序号
     */
	@Schema(description = "班组类型序号")
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 班组类型编号
     */
	@Schema(description = "班组类型编号")
	@TableField(value = "type_def_code")
	private String typeDefCode;

    /**
     * 班组类型名称
     */
	@Schema(description = "班组类型名称")
	@TableField(value = "type_def_name")
	@NotBlank(message = "班组类型名称不能为空")
	@OpLogField(name = "班组类型名称")
	private String typeDefName;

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
	 * 创建人姓名
	 */
	@TableField(exist = false)
	private String createByNickname;

	/**
	 * 更新人姓名
	 */
	@TableField(exist = false)
	private String updateByNickname;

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


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
