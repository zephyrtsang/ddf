package com.yelink.dfs.entity.maintain;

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

/**
 * @author zhuangweiqin
 * @Date 2021-10-19 10:35
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_maintain_scheme_facilities")
public class MaintainSchemeFacilitiesEntity extends Model<MaintainSchemeFacilitiesEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 方案id
     */
	@TableField(value = "scheme_id")
	private Integer schemeId;

    /**
     * 工位id
     */
	@TableField(value = "fid")
	private Integer fid;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
