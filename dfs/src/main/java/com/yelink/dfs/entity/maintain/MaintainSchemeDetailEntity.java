package com.yelink.dfs.entity.maintain;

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
 * @author zhuangweiqin
 * @Date 2021-10-19 10:35
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_maintain_scheme_detail")
public class MaintainSchemeDetailEntity extends Model<MaintainSchemeDetailEntity> {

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
     * 维修定义id
     */
    @TableField(value = "maintain_id")
    private Integer maintainId;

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
