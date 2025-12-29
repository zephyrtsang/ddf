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

/**
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_scheme_defect_type_sort")
public class SchemeDefectTypeSortEntity extends Model<SchemeDefectTypeSortEntity> {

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
     * 不良类型
     */
	@TableField(value = "defect_type")
	private String defectType;

	/**
	 * 排序号
	 */
	@TableField(value = "seq")
	private Integer seq;

	/**
	 * 方案类型 defect=质检, maintain=维修
	 */
	@TableField(value = "scheme_type")
	private String schemeType;


}
