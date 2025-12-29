package com.yelink.dfs.entity.manufacture;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:14
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_guidance")
public class GuidanceEntity extends Model<GuidanceEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 作业指导id
     */
    @TableId(value = "guidance_id", type = IdType.AUTO)
    private Integer guidanceId;

    /**
     * 标题
     */
    @TableField(value = "title")
    private String title;

    /**
     * 内容（可能是富文本，url）
     */
    @TableField(value = "content")
    private String content;

    /**
     * 产品编码
     */
    @NotBlank(message = "产线编号不能为空")
    @TableField(value = "product_code")
    private String productCode;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_date")
    private Date createDate;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_date")
    private Date updateDate;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;


    @Override
    public Serializable pkVal() {
        return this.guidanceId;
    }

}
