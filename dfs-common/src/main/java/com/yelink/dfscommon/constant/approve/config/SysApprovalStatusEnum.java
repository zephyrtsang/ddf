package com.yelink.dfscommon.constant.approve.config;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhuang
 * @Date 2021/10/9 11:10
 */
public enum SysApprovalStatusEnum {

    /**
     * 审批状态枚举
     */
    TO_BE_APPROVAL(1, null,"待审批"),
    APPROVED(2, 2,"已通过"),
    REJECTED(3, 3,"已驳回")
    ;

    private final Integer code;
    private final Integer wechatCode;
    private final String name;

    SysApprovalStatusEnum(int code, Integer wechatCode, String name) {
        this.code = code;
        this.wechatCode = wechatCode;
        this.name = name;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Integer getWechatCode() {
        return wechatCode;
    }

    public static String getNameByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (SysApprovalStatusEnum cycleEnum : SysApprovalStatusEnum.values()) {
            if (cycleEnum.code.equals(code)) {
                return cycleEnum.name;
            }
        }
        return null;
    }
    public static Integer getCodeByName(String name) {
        for (SysApprovalStatusEnum stateEnum : SysApprovalStatusEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

    public static SysApprovalStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (SysApprovalStatusEnum cycleEnum : SysApprovalStatusEnum.values()) {
            if (cycleEnum.code.equals(code)) {
                return cycleEnum;
            }
        }
        return null;
    }

    public static Integer getCodeByWechatCode(Integer wechatCode) {
        if (wechatCode == null) {
            return null;
        }
        for (SysApprovalStatusEnum cycleEnum : SysApprovalStatusEnum.values()) {
            if (wechatCode.equals(cycleEnum.wechatCode)) {
                return cycleEnum.getCode();
            }
        }
        return null;
    }

    public static List<SysApprovalStatusEnum> getSystemValues() {
        List<SysApprovalStatusEnum> statusEnums = new ArrayList<>();
        statusEnums.add(SysApprovalStatusEnum.TO_BE_APPROVAL);
        statusEnums.add(SysApprovalStatusEnum.APPROVED);
        statusEnums.add(SysApprovalStatusEnum.REJECTED);
        return statusEnums;
    }

}
