package com.yelink.dfs.entity.defect;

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
 * @Date 2021-10-19 10:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_defect_scheme_detail")
public class DefectSchemeDetailEntity extends Model<DefectSchemeDetailEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value = "detail_id", type = IdType.AUTO)
	private Integer detailId;

    /**
     * 方案id
     */
	@TableField(value = "scheme_id")
	private Integer schemeId;

    /**
     * 不良定义id
     */
	@TableField(value = "defect_id")
	private Integer defectId;

	/**
	 * 备注
	 */
	@TableField(value = "remark")
	private String remark;


	@Override
	public Serializable pkVal() {
		return this.detailId;
	}

}
