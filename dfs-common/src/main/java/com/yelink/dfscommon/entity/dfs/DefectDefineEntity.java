package com.yelink.dfscommon.entity.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefectDefineEntity  {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	private Integer defectId;

    /**
     * 不良编号
     */
	private String defectCode;

    /**
     * 不良名称
     */
	private String defectName;

    /**
     * 不良类型
     */
	private String defectType;
	
	/**
     * 状态
     */
	private Integer state;

    /**
     * 不良描述
     */
	private String description;

    /**
     * 备注
     */
	private String remark;

    /**
     * 创建人
     */
	private String createBy;

    /**
     * 修改人
     */
	private String updateBy;

    /**
     * 创建时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

    /**
     * 修改时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date updateTime;

	/**
	 * 状态
	 */
	private String stateName;
	
	/**
	 * 不良类型
	 */
	private String defectTypeName;

	/**
	 * 创建人
	 */
	private String createByName;

	/**
	 * 修改人
	 */
	private String updateByName;

}
