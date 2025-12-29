package com.yelink.dfscommon.entity.dfs.supplier;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-08 10:08
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierEntity  {

    private static final long serialVersionUID = 1L;

    /**
     * 供应商ID
     */
    private Integer id;

    /**
     * 供应商编码
     */

    private String code;

    /**
     * 供应商名称
     */
    private String name;

    /**
     * 联系方式
     */
    private String phone;

    /**
     * 地址
     */
    private String addr;

    /**
     * 类型（合格供应商：1001，导入供应商：1002，临时供应商：1003，非合格供应商：1004 委外供应商：1005）
     */
    private String  type;

    /**
     * 状态
     */
    private Integer state;

    /**
     * 联系人
     */
    private String contacts;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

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
     * 备注
     */
    private String remark;

    /**
     * 关联的原料对象
     */
    private List<MaterialEntity> bomEntities;

}
