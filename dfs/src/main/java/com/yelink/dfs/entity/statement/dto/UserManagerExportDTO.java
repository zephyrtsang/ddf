package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.constant.user.EmployeeEnum;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfscommon.constant.dfs.EnabledEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/**
 * @author sunwu
 * @Date 2022/6/20 14:32
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserManagerExportDTO {
    // 用户名 姓名	性别	角色	手机号	工号	部门	账号状态	录入状态

    @ExcelProperty(value = "用户名")
    private String username;

    @ExcelProperty(value = "姓名")
    private String nickname;

    @ExcelProperty(value = "性别")
    private String sexStr;
    /**
     * 性别 1-女 2-男
     */
    @ExcelIgnore
    private Integer sex;

    @ExcelProperty(value = "角色")
    private String roleName;

    @ExcelProperty(value = "手机号")
    private String mobile;

    @ExcelProperty(value = "工号")
    private String jobNumber;

    @ExcelProperty(value = "部门")
    private String departmentName;

    @ExcelProperty(value = "账号状态")
    private String enabled;

    @ExcelProperty(value = "录入状态")
    private String entryStatus;


    public static UserManagerExportDTO convertToExportDTO(SysUserEntity userEntity) {
        return UserManagerExportDTO.builder()
                .username(userEntity.getUsername())
                .nickname(userEntity.getNickname())
                .sex(userEntity.getSex())
                .sexStr(EmployeeEnum.getNameByCode(userEntity.getSex()) != null ? EmployeeEnum.getNameByCode(userEntity.getSex()) : "--")
                .roleName(userEntity.getRoleName())
                .mobile(userEntity.getMobile())
                .jobNumber(userEntity.getJobNumber())
                .departmentName(userEntity.getDepartmentName())
                .enabled(EnabledEnum.getNameByCode(userEntity.getEnabled()))
                .entryStatus(StringUtils.isNotEmpty(userEntity.getSignatureUrl()) ? "已录入" : "未录入")
                .build();
    }
}
