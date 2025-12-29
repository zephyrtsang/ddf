package com.yelink.dfscommon.constant.approve.config;

import java.util.ArrayList;
import java.util.List;

/**
 * 企业微信状态映射系统状态枚举
 * @author zhuang
 * @Date 2021/10/9 11:10
 */
public enum WechatApprovalStatusEnum {

    /**
     * 审批状态枚举
     */
    TO_BE_SUBMIT(0, null,"待提交"),
    TO_BE_APPROVAL(1, null,"待审批"),
    APPROVED(2, 2,"已通过"),
    REJECTED(3, 3,"已驳回"),
    CANCELLED(4, 4,"已撤销"),
    UNDER_APPROVAL(5, 1,"审批中"),
    SUBMITTED(6, null, "已提交"),
    NOTIFIED(7, null, "已抄送"),
    ;

    private final Integer code;
    private final Integer wechatCode;
    private final String name;

    WechatApprovalStatusEnum(int code, Integer wechatCode, String name) {
        this.code = code;
        this.wechatCode = wechatCode;
        this.name = name;
    }

    public Integer getCode() {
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
        for (WechatApprovalStatusEnum cycleEnum : WechatApprovalStatusEnum.values()) {
            if (cycleEnum.code.equals(code)) {
                return cycleEnum.name;
            }
        }
        return null;
    }
    public static Integer getCodeByName(String name) {
        for (WechatApprovalStatusEnum stateEnum : WechatApprovalStatusEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

    public static WechatApprovalStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (WechatApprovalStatusEnum cycleEnum : WechatApprovalStatusEnum.values()) {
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
        for (WechatApprovalStatusEnum cycleEnum : WechatApprovalStatusEnum.values()) {
            if (wechatCode.equals(cycleEnum.wechatCode)) {
                return cycleEnum.getCode();
            }
        }
        return null;
    }

    public static List<WechatApprovalStatusEnum> getSystemValues() {
        List<WechatApprovalStatusEnum> statusEnums = new ArrayList<>();
        statusEnums.add(WechatApprovalStatusEnum.TO_BE_SUBMIT);
        statusEnums.add(WechatApprovalStatusEnum.TO_BE_APPROVAL);
        statusEnums.add(WechatApprovalStatusEnum.APPROVED);
        statusEnums.add(WechatApprovalStatusEnum.REJECTED);
        return statusEnums;
    }

    /**
     * 节点是否高亮
     * @param code
     * @return
     */
    public static Boolean getIsHighlight(Integer code) {
        // 状态为空、待审批不高亮
        if (code == null || TO_BE_APPROVAL.getCode().equals(code)) {
            return false;
        }
        return true;
    }

    /**
     * 用户是否高亮
     * @param code
     * @return
     */
    public static Boolean getUserIsHighlight(Integer code) {
        // 状态为空、待审批、审批中不高亮
        if (code == null || TO_BE_APPROVAL.getCode().equals(code) || UNDER_APPROVAL.getCode().equals(code)) {
            return false;
        }
        return true;
    }

}
