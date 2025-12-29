package com.yelink.dfs.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuangweiqin
 * @Date 2021-05-07 19:19
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_department_user")
public class DepartmentUserEntity extends Model<DepartmentUserEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 部门id
     */
    @Schema(description = "部门id")
    @TableField(value = "department_id")
    private String departmentId;

    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @TableField(value = "user_id")
    private Integer userId;

    /**
     * 人员名称
     */
    @Schema(description = "人员名称")
    @TableField(exist = false)
    private String nickname;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    @TableField(exist = false)
    private String username;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
