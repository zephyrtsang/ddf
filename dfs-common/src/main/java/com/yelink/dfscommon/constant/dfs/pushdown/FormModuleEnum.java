package com.yelink.dfscommon.constant.dfs.pushdown;

import lombok.Getter;

/**
 * 表单所属模块
 * @author idea
 */
public enum FormModuleEnum {

    /**
     * 表单所属模块
     */
    LIST("list", "列表页"),
    EDIT_CREATE("edit-create", "编辑页-创建态"),
    EDIT_OTHER("edit-other", "编辑页-其他态"),
    DETAIL("detail", "详情页"),
    ;
    @Getter
    private final String moduleCode;
    @Getter
    private final String moduleName;


    FormModuleEnum(String moduleCode, String moduleName) {
        this.moduleCode = moduleCode;
        this.moduleName = moduleName;
    }

}
