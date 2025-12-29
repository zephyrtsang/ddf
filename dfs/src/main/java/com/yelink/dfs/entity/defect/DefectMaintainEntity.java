package com.yelink.dfs.entity.defect;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author wuzp
 * @Date 2023-09-01 15:18
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_defect_maintain")
public class DefectMaintainEntity extends Model<DefectMaintainEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value = "defect_maintain_id", type = IdType.AUTO)
	private Integer defectMaintainId;

	/**
	 * 主键
	 */
	@TableField(value = "defect_id")
	@OpLogField(name = "不良ID", isKey = true)
	private Integer defectId;

	/**
	 * 主键
	 */
	@TableField(value = "maintain_id")
	@OpLogField(name = "维修ID", isKey = true)
	private Integer maintainId;

    /**
     * 不良编号
     */
    @TableField(exist = false)
    private String defectCode;

    /**
     * 不良名称
     */
    @TableField(exist = false)
    private String defectName;

    /**
     * 维修编号
     */
    @TableField(exist = false)
    private String maintainCode;

    /**
     * 维修名称
     */
    @TableField(exist = false)
    private String maintainName;

    /**
     * 维修类型
     */
    @TableField(exist = false)
    private String maintainType;

    /**
     * 维修类型名称
     */
    @TableField(exist = false)
    private String maintainTypeName;

}
