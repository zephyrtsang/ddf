package com.yelink.dfs.entity.notice;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.notice.NoticeLimitScopeEnum;
import com.yelink.dfs.constant.notice.NoticeMethodEnum;
import com.yelink.dfs.constant.notice.NoticeStateEnum;
import com.yelink.dfs.constant.notice.NoticeTriggerModeEnum;
import com.yelink.dfs.entity.notice.dto.NoticeDetailDTO;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 *
 * 消息通知配置表
 * @author yejiarun1
 * @Date 2022-05-10 18:06
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_circulation_notice_config")
public class InfoNoticeConfigEntity extends Model<InfoNoticeConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 通知名称
     */
    @TableField(value = "config_name")
    @OpLogField(name = "通知名称", isKey = true)
    private String configName;

    /**
     * 通知类型
     */
    @TableField(value = "notice_type")
    @OpLogField(name = "通知类型", enumClass = NoticeTypeEnum.class)
    private String noticeType;

    /**
     * 通知内容
     */
    @TableField(value = "notice_content")
    @OpLogField(name = "通知内容")
    private String noticeContent;

    /**
     * 频率
     */
    @TableField(value = "frequency")
    @OpLogField(name = "频率")
    private Double frequency;

    /**
     * 通知方式
     */
    @TableField(value = "notice_method")
    @OpLogField(name = "通知方式", enumClass = NoticeMethodEnum.class)
    private Integer noticeMethod;

    /**
     * 通知启用状态
     */
    @TableField(value = "state")
    @OpLogField(name = "通知启用状态", enumClass = NoticeStateEnum.class)
    private Integer state;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 创建人名称
     */
    @TableField(exist = false)
    private String createByNickName;
    /**
     * 更新人名称
     */
    @TableField(exist = false)
    private String updateByNickName;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 前端级联选择器回显字段
     */
    @TableField(value = "contact_ids")
    private String contactIds;

    /**
     * 前端级联选择器回显字段
     */
    @TableField(value = "send_contact_ids")
    private String sendContactIds;

    /**
     * 限制范围
     */
    @TableField(value = "limit_scope")
    @OpLogField(name = "限制范围", enumClass = NoticeLimitScopeEnum.class)
    private String limitScope;

    /**
     * 触发方式（auto-自动 manual-手动）
     * {@link NoticeTriggerModeEnum}
     */
    @TableField(value = "trigger_mode")
    @OpLogField(name = "触发方式", enumClass = NoticeTriggerModeEnum.class)
    private String triggerMode;

    /**
     * 是否重复通知
     */
    @TableField(value = "is_notice_repeat")
    @OpLogField(name = "是否重复通知")
    private Boolean isNoticeRepeat;

    /**
     * 重发最大次数
     */
    @TableField(value = "max_repeat_notice")
    @OpLogField(name = "重发最大次数")
    private Integer maxRepeatNotice;

    /**
     * 不良数量
     */
    @TableField(value = "defect_num")
    @OpLogField(name = "不良数量")
    private Double defectNum;

    /**
     * 不良率
     */
    @TableField(value = "defect_rate")
    @OpLogField(name = "不良率")
    private Double defectRate;

    /**
     * 检验状态
     */
    @TableField(value = "check_state")
    @OpLogField(name = "检验状态")
    private String checkState;

    /**
     * 限制范围名称
     */
    @TableField(exist = false)
    private String limitScopeName;

    /**
     * 触发方式名称
     */
    @TableField(exist = false)
    private String triggerModeName;

    /**
     * 是否重复通知
     */
    @TableField(exist = false)
    private String isNoticeRepeatName;

    /**
     * redisKey消息唯一标识
     */
    @TableField(exist = false)
    private String redisKey;

    /**
     * 通知启用状态
     */
    @TableField(exist = false)
    private String stateName;

    /**
     * 通知方式
     */
    @TableField(exist = false)
    private String noticeMethodName;

    /**
     * 通知类型
     */
    @TableField(exist = false)
    private String noticeTypeName;

    /**
     * 通知接收人员
     */
    @TableField(exist = false)
    private List<InfoNoticeContactEntity> contacts;

    /**
     * 通知发送人员
     */
    @TableField(exist = false)
    private List<InfoNoticeContactEntity> sendContacts;

    /**
     * 产线
     */
    @TableField(exist = false)
    private List<InfoNoticeLineEntity> lines;

    /**
     * 不良
     */
    @TableField(exist = false)
    private List<InfoNoticeDefectEntity> defects;

    /**
     * 工序
     */
    @TableField(exist = false)
    private List<InfoNoticeProcedureEntity> procedures;

    /**
     * 送检类型
     */
    @TableField(exist = false)
    private List<InfoNoticeInspectTypeEntity> inspectTypes;

    /**
     * 送检阶段
     */
    @TableField(exist = false)
    private List<InfoNoticeInspectProcessEntity> inspectProcesses;

    /**
     * 通知接收角色id，多个逗号分隔
     */
    @TableField(value = "contact_roles")
    private String contactRoles;

    /**
     * 通知发送角色id，多个逗号分隔
     */
    @TableField(value = "send_contact_roles")
    private String sendContactRoles;

    /**
     * 通知详情(占位符集合) 多个按,分隔
     */
    @TableField(value = "notice_detail")
    @OpLogField(name = "通知详情")
    private String noticeDetail;

    @TableField(exist = false)
    private List<NoticeDetailDTO> noticeDetailList;

    public void formatNoticeDetail() {
        try {
            noticeDetail = JacksonUtil.toJSONStringIfNull(noticeDetailList);
        }catch (Exception e) {
            System.out.printf("通知详情转换字符串异常:%s%n", e.getMessage());
            noticeDetail = null;
        }
    }
    public List<NoticeDetailDTO> getNoticeDetailList() {
        if(StringUtils.isBlank(noticeDetail)) {
            return Collections.emptyList();
        }
        try {
            return JacksonUtil.parseArray(noticeDetail, NoticeDetailDTO.class);
        }catch (Exception e) {
            System.out.printf("通知详情转换实例异常:%s%n", e.getMessage());
            return Collections.emptyList();
        }
    }
}
