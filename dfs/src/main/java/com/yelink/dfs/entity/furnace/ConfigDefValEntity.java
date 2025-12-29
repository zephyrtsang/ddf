package com.yelink.dfs.entity.furnace;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuang
 * @Date 2021-10-22 16:04
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_config_def_val")
public class ConfigDefValEntity extends Model<ConfigDefValEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 工位ID
     */
	@TableField(value = "fid")
	private Integer fid;

    /**
     * 编码
     */
	@TableField(value = "code")
	private String code;

    /**
     * 名称
     */
	@TableField(value = "name")
	private String name;

    /**
     * 缺省值
     */
	@TableField(value = "def_val")
	private Double defVal;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
