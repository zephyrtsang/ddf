package com.yelink.dfscommon.entity.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author xiong
 * @Date 2021-04-06 21:00
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CustomerEntity {
    /**
     * 客户id
     */
    private Integer customerId;

    /**
     * 客户编码
     */
    private String customerCode;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 客户联系方式
     */
    private String customerMobile;

//    /**
//     * 客户地址
//     */
//    private String customerAddr;


    /**
     * 业务员
     */
    private String salesman;

    /**
     * 本厂对接人（已废弃，请使用salesman字段）
     * @deprecated 请使用 salesman 字段
     */
    @Deprecated
    public String getCusSuccessor() {
        return this.salesman;
    }

    /**
     * 本厂对接人（已废弃，请使用salesman字段）
     * @deprecated 请使用 salesman 字段
     */
    @Deprecated
    public void setCusSuccessor(String cusSuccessor) {
        this.salesman = cusSuccessor;
    }

    /**
     * 客户状态（创建1-批准2)
     */
    private Integer cusState;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 修改人
     */
    private String updateBy;

    /**
     * 审核人
     */
    private String approver;

    /**
     * 实际审批人
     */
    private String actualApprover;

    /**
     * 审批状态
     */
    private Integer approvalStatus;

    /**
     * 审批建议
     */
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 客户联系人
     */
    private String customerContacts;

    /**
     * 传真
     */
    private String email;

}
