package com.yelink.dfs.open.v1.user.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description: 查询用户对外接口
 * @Author: SQ
 * @Date: 2022/1/26 17:16
 * @Version:1.0
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UserSelectOpenDTO {

    /**
     * 更新开始时间
     */
    @Schema(description = "更新开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String updateStartTime;
    /**
     * 更新结束时间
     */
    @Schema(description = "更新结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String updateEndTime;
    /**
     * 用户名称
     */
    @Schema(description = "用户名称")
    private String nickname;
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;
    /**
     * 每页显示条数
     */
    @Schema(description = "每页显示条数")
    private Integer size;
    /**
     * 用户账号
     */
    @Schema(description = "用户账号")
    private String username;
    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Integer id;
    /**
     * 账户是否可用
     */
    @Schema(description = "账户是否可用  enable-启用  disable-禁用")
    private String enable;
    /**
     * 多个用户名
     */
    @Schema(description = "多个用户名")
    private List<String> userNames;
    /**
     * 部门id
     */
    @Schema(description = "部门id")
    private List<Integer> departmentIds;
    /**
     * 部门编码(仅支持精准查询)
     */
    @Schema(description = "部门编码(仅支持精准查询)")
    private List<String> departmentCodes;
    /**
     * 部门名称(支持模糊查询)
     */
    @Schema(description = "部门名称(支持模糊查询)")
    private String departmentName;
    /**
     * 部门名称(仅支持精准查询)
     */
    @Schema(description = "部门名称(仅支持精准查询)")
    private List<String> departmentNames;
    /**
     * 角色名称(支持模糊查询)
     */
    @Schema(description = "角色名称(支持模糊查询)")
    private String roleName;

    @Schema(description = "角色编码(支持模糊查询)")
    private String roleCode;
    /**
     * 角色名称(仅支持精准查询)
     */
    @Schema(description = "角色名称(仅支持精准查询)")
    private List<String> roleNames;

    /**
     * 手机号码
     */
    @Schema(description = "手机号码")
    private String mobile;

    /**
     * 是否仅查询简单的信息（不包含关联的数据）
     *
     * @param
     * @return
     */
    @Schema(description = "是否仅查询简单的信息（不包含关联的数据）")
    private Boolean isShowSimpleInfo;

    @Schema(description = "工号")
    private String jobNumber;
}
