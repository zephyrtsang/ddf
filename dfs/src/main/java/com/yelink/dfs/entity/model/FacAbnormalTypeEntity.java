package com.yelink.dfs.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2021-07-28 16:10
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "facAbnormalTypeServiceImpl", method = "getById", param = "id")
@TableName("dfs_fac_abnormal_type")
public class FacAbnormalTypeEntity extends Model<FacAbnormalTypeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工位类型id
     */
    @NotNull(message = "工位类型id不能为空")
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 工位类型名字
     */
    @NotNull(message = "工位类型名字不能为空")
    @TableField(value = "fac_type_name")
    @OpLogField(name = "工位类型名字", isKey = true)
    private String facTypeName;

    /**
     * 工艺编号
     */
    @NotNull(message = "工艺编号不能为空")
    @TableField(value = "craft_code")
    @OpLogField(name = "工艺编号", isKey = true)
    private String craftCode;

    /**
     * 工序编号
     */
    @NotNull(message = "工序编号不能为空")
    @TableField(value = "procedure_code")
    @OpLogField(name = "工序编号", isKey = true)
    private String procedureCode;

    /**
     * 不良类型名字
     */
    @NotNull(message = "不良类型名字不能为空")
    @TableField(value = "abnormal_name")
    @OpLogField(name = "不良类型名字")
    private String abnormalName;

    /**
     * CreateBy
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * CreateDate
     */
    @TableField(value = "create_date")
    private Date createDate;

    /**
     * UpdateBy
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * UpdateDate
     */
    @TableField(value = "update_date")
    private Date updateDate;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
