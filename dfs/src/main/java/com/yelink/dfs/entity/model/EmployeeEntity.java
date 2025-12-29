package com.yelink.dfs.entity.model;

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

import java.io.Serializable;
import java.util.Date;

/**
 * @author xiongsili
 * @Date 2021-03-05 10:42
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_employee")
public class EmployeeEntity extends Model<EmployeeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 年龄
     */
    @TableField(value = "age")
    private Integer age;

    /**
     * 姓名
     */
    @TableField(value = "name")
    private String name;

    /**
     * 性别 0-男 1-女
     */
    @TableField(value = "sex")
    private Integer sex;

    /**
     * 性别 0-男 1-女
     */
    @TableField(exist = false)
    private String sexName;


    /**
     * 工号
     */
    @TableField(value = "job_number")
    private String jobNumber;

    /**
     * 手机号
     */
    @TableField(value = "mobile")
    private String mobile;

    /**
     * 邮箱
     */
    @TableField(value = "email")
    private String email;

    /**
     * 身份证
     */
    @TableField(value = "id_card")
    private String idCard;

    /**
     * 技能等级 1-初级，2-中级，3-高级
     */
    @TableField(value = "skill_level")
    private Integer skillLevel;
    /**
     * 技能等级 1-初级，2-中级，3-高级
     */
    @TableField(exist = false)
    private String levelName;

    /**
     * 微信号
     */
    @TableField(value = "wechat_id")
    private String wechatId;

    /**
     * 所属部门
     */
    @TableField(value = "department_id")
    private Integer departmentId;

    /**
     * 所属工位
     */
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 入职日期
     */
    @TableField(value = "entry_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date entryDate;

    /**
     * 职务
     */
    @TableField(value = "post")
    private String post;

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

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 所属工位名称
     *
     * @return
     */
    @TableField(exist = false)
    private String fname;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
