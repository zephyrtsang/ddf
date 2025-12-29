package com.yelink.dfscommon.dto.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2023/10/30 17:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WeChatApprovalChangeDTO {
    /**
     * 审批编号
     */
    private String spNo;
    /**
     * 审批申请类型名称（审批模板名称）
     */
    private String spName;
    /**
     * 申请单状态：1-审批中；2-已通过；3-已驳回；4-已撤销；6-通过后撤销；7-已删除；10-已支付
     */
    private Integer spStatus;
    /**
     * 审批模板id
     */
    private String templateId;
    /**
     * 审批申请提交时间,Unix时间戳
     */
    private String applyTime;
    /**
     * 	审批流程信息，可能有多个审批节点。
     */
    private List<SpRecord> spRecords;
    /**
     * 抄送信息,可能有多个抄送节点
     */
    private List<String> notifyerUserIds;
    /**
     * 审批申请备注信息，可能有多个备注节点
     */
    private List<Comment> comments;
    /**
     * 审批申请状态变化类型：1-提单；2-同意；3-驳回；4-转审；5-催办；6-撤销；8-通过后撤销；10-添加备注
     */
    private Integer statuChangeEvent;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SpRecord {
        /**
         * SpRecord	审批流程信息，可能有多个审批节点。
         * └ SpStatus	审批节点状态：1-审批中；2-已同意；3-已驳回；4-已转审
         * └ ApproverAttr	节点审批方式：1-或签；2-会签
         * └ Details	审批节点详情。当节点为标签或上级时，一个节点可能有多个分支
         * └ └ Approver	分支审批人
         * └ └ └ UserId	分支审批人userid
         * └ └ Speech	审批意见字段
         * └ └ SpStatus	分支审批人审批状态：1-审批中；2-已同意；3-已驳回；4-已转审
         * └ └ SpTime	节点分支审批人审批操作时间，0为尚未操作
         * └ └ Attach	节点分支审批人审批意见附件
         */
        /**
         * 审批节点状态：1-审批中；2-已同意；3-已驳回；4-已转审
         */
        private Integer spStatus;
        /**
         * 节点审批方式：1-或签；2-会签
         */
        private Integer approverAttr;
        /**
         * 备注文本内容
         */
        private List<SpRecordDetail> details;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SpRecordDetail {
        /**
         * 分支审批人userid
         */
        private String userId;
        /**
         * 审批意见字段
         */
        private String speech;
        /**
         * 分支审批人审批状态：1-审批中；2-已同意；3-已驳回；4-已转审
         */
        private Integer spStatus;
        /**
         * 节点分支审批人审批操作时间，0为尚未操作
         */
        private String spTime;
        /**
         * 节点分支审批人审批意见附件
         */
        private String attach;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Comment {
        /**
         * 备注人userid
         */
        private String userId;
        /**
         * 备注id
         */
        private String commentId;
        /**
         * 备注文本内容
         */
        private String commentContent;
        /**
         * 备注提交时间
         */
        private String commentTime;
    }
}
