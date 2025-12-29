package com.yelink.dfs.entity.defect.vo;

import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SchemeDefectTypeSortElementVO {


    /**
     * 不良类型
     */
	@OpLogField(name = "不良类型")
	private String defectType;

	/**
	 * 不良类型
	 */
	@OpLogField(name = "不良类型", isKey = true)
	private String defectName;

	/**
	 * 排序号
	 */
	private Integer seq;

	/**
	 * 主键
	 */
	@OpLogField(name = "主键")
	private Integer id;

}
