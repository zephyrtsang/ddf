package com.yelink.dfs.entity.user.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.user.EmployeeEnum;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfscommon.constant.dfs.EnabledEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

/**
 * @description: 用户信息导出DTO
 * @author: system
 * @time: 2025/07/15
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserExportDTO {

    /**
     * 用户名
     */
    @ExcelProperty(value = "用户名")
    private String username;

    /**
     * 用户姓名
     */
    @ExcelProperty(value = "用户姓名")
    private String nickname;

    /**
     * 年龄
     */
    @ExcelProperty(value = "年龄")
    private Integer age;

    /**
     * 性别名称
     */
    @ExcelProperty(value = "性别")
    private String sexName;

    /**
     * 性别 1-女 2-男
     */
    @ExcelIgnore
    private Integer sex;

    /**
     * 角色名称
     */
    @ExcelProperty(value = "用户角色")
    private String roleName;

    /**
     * 手机号
     */
    @ExcelProperty(value = "手机号")
    private String mobile;

    /**
     * 工号
     */
    @ExcelProperty(value = "工号")
    private String jobNumber;

    /**
     * 部门名称
     */
    @ExcelProperty(value = "部门名称")
    private String departmentName;

    /**
     * 微信号
     */
    @ExcelProperty(value = "微信号")
    private String wechat;

    /**
     * 职务
     */
    @ExcelProperty(value = "职务")
    private String post;

    /**
     * 入职日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @ExcelProperty(value = "入职日期")
    private Date entryDate;

    /**
     * 邮箱
     */
    @ExcelProperty(value = "邮箱")
    private String email;

    /**
     * 账号状态
     */
    @ExcelProperty(value = "账号状态")
    private String enabled;

    /**
     * 身份证号码
     */
    @ExcelProperty(value = "身份证号码")
    private String idCard;

    /**
     * 技能等级名称
     */
    @ExcelProperty(value = "技能等级")
    private String skillLevelName;

    /**
     * 技能等级 1-初级，2-中级，3-高级
     */
    @ExcelIgnore
    private Integer skillLevel;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 创建人
     */
    @ExcelProperty(value = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "更新时间")
    private Date updateTime;

    /**
     * 更新人
     */
    @ExcelProperty(value = "更新人")
    private String updateBy;

    /**
     * 录入状态
     */
    @ExcelProperty(value = "录入状态")
    private String entryStatus;

    /**
     * 厂区名称
     */
    @ExcelProperty(value = "厂区名称")
    private String aname;

    /**
     * 岗位名称
     */
    @ExcelProperty(value = "岗位名称")
    private String postNames;

    /**
     * 将SysUserEntity转换为UserExportDTO
     *
     * @param userEntity 用户实体
     * @return UserExportDTO
     */
    public static UserExportDTO convertToExport(SysUserEntity userEntity) {
        return UserExportDTO.builder()
                .username(userEntity.getUsername())
                .nickname(userEntity.getNickname())
                .age(userEntity.getAge())
                .sex(userEntity.getSex())
                .sexName(getSexName(userEntity.getSex()))
                .roleName(userEntity.getRoleName())
                .mobile(userEntity.getMobile())
                .jobNumber(userEntity.getJobNumber())
                .departmentName(userEntity.getDepartmentName())
                .wechat(userEntity.getWechat())
                .post(userEntity.getPost())
                .entryDate(userEntity.getEntryDate())
                .email(userEntity.getEmail())
                .enabled(EnabledEnum.getNameByCode(userEntity.getEnabled()))
                .idCard(userEntity.getIdCard())
                .skillLevel(userEntity.getSkillLevel())
                .skillLevelName(getSkillLevelName(userEntity.getSkillLevel()))
                .createTime(userEntity.getCreateTime())
                .createBy(userEntity.getCreateBy())
                .updateTime(userEntity.getUpdateTime())
                .updateBy(userEntity.getUpdateBy())
                .entryStatus(StringUtils.isNotEmpty(userEntity.getSignatureUrl()) ? "已录入" : "未录入")
                .aname(userEntity.getAname())
                .postNames(userEntity.getPostNames())
                .build();
    }

    /**
     * 获取性别名称
     *
     * @param sex 性别代码
     * @return 性别名称
     */
    private static String getSexName(Integer sex) {
        if (sex == null) {
            return null;
        }
        return EmployeeEnum.getNameByCode(sex);
    }

    /**
     * 获取技能等级名称
     *
     * @param skillLevel 技能等级代码
     * @return 技能等级名称
     */
    private static String getSkillLevelName(Integer skillLevel) {
        if (skillLevel == null) {
            return null;
        }
        switch (skillLevel) {
            case 1:
                return "初级";
            case 2:
                return "中级";
            case 3:
                return "高级";
            default:
                return null;
        }
    }
}
