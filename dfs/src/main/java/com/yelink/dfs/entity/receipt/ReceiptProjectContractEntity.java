package com.yelink.dfs.entity.receipt;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;
import java.util.Date;

/**
 * @author wuzhipan
 * @Date 2023-10-11 20:01
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_receipt_project_contract")
// @LogTag(bean = "ReceiptProjectContractServiceImpl", method = "getById", param = "id")
public class ReceiptProjectContractEntity extends Model<ReceiptProjectContractEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 项目ID
     */
    @TableField(value = "project_define_id")
    private Integer projectDefineId;


    /**
     * 项目名称
     */
    @TableField(value = "project_define_name")
    private String projectDefineName;

    /**
     * 合同ID
     */
    @TableField(value = "contract_id")
    private Integer contractId;

    /**
     * 合同名称
     */
    @TableField(value = "contract_name")
    private String contractName;

    /**
     * 单据ID
     */
    @TableField(value = "relation_id")
    private Integer relationId;

    /**
     * 类型
     */
    @TableField(value = "type")
    private String type;

    /**
     * 关联单据
     */
    @Schema(description = "关联单据")
    @TableField(exist = false)
    private String relationNumber;

    /**
     * 项目任务编码
     */
    @Schema(description = "项目任务编码")
    @TableField(exist = false)
    private String projectNodeIds;

    /**
     * 项目任务名称
     */
    @Schema(description = "项目任务名称")
    @TableField(exist = false)
    private String projectNodeName;

    /**
     * 单据创建人
     */
    @Schema(description = "单据创建人")
    @TableField(exist = false)
    private String createBy;

    /**
     * 单据创建时间
     */
    @Schema(description = "单据创建时间")
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
