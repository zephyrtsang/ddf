package com.yelink.dfs.entity.user.dto;

import com.yelink.dfs.entity.user.vo.SysPermissionVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-05-10 11:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysPermissionDTO {
    /**
     * 一级权限ID
     */
    private String firstMenuId;
    /**
     * 二级权限ID
     */
    private String secondMenuId;
    /**
     * 三级权限ID
     */
    private String thirdMenuId;
    /**
     * 一级菜单名称
     */
    private String firstMenu;
    /**
     * 二级菜单名称
     */
    private String secondMenu;
    /**
     * 三级菜单名称
     */
    private String thirdMenu;
    /**
     * 操作菜单名称
     */
    private List<SysPermissionVO> operateList;
    /**
     * 是否存在子菜单
     */
    private Boolean hasChildren;
    /**
     * 一级菜单是否选择
     */
    private Boolean isCheckedFirstMenu;
    /**
     * 二级菜单是否选择
     */
    private Boolean isCheckedSecondMenu;
    /**
     * 三级菜单是否选择
     */
    private Boolean isCheckedThirdMenu;
    /**
     * 一级包含多少三级菜单
     */
    private Integer children;

    /**
     * 二级包含多少三级菜单
     */
    private Integer childrenSecond;

    /**
     * 是否为系统字段
     */
    private Boolean isSysData;

}
