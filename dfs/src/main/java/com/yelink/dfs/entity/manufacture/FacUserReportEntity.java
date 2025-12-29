package com.yelink.dfs.entity.manufacture;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-07-27 21:13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_fac_user_report")
public class FacUserReportEntity extends Model<FacUserReportEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 工位id
     */
	@TableField(value = "fid")
	private Integer fid;

    /**
     * 工单
     */
	@TableField(value = "work_order")
	private String workOrder;

    /**
     * 账号
     */
	@TableField(value = "username")
	private String username;

    /**
     * 中文名
     */
	@TableField(value = "nickname")
	private String nickname;

    /**
     * 状态
     */
	@TableField(value = "state")
	private Integer state;

    /**
     * 创建时间
     */
	@TableField(value = "create_time")
	private Date createTime;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
