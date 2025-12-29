package com.yelink.dfs.entity.target.vo;

import com.yelink.dfs.constant.target.TargetAlarmRuleTypeEnum;
import com.yelink.dfs.constant.target.TargetAlarmTypeEnum;
import com.yelink.dfs.entity.target.dto.TargetAlarmRuleDTO;
import lombok.Data;
import lombok.ToString;

import java.util.List;
import java.util.Optional;

/**
 * 指标告警
 * @author shiqidi
 */
@Data
@ToString
public class TargetAlarmVO {

    private Integer id;

    /**
     * 编码
     */
    private String targetName;

    /**
     * 告警定义id
     */
    private String alarmDefinitionCode;
    /**
     * 告警定义名称
     */
    private String alarmDefinitionName;


    private TargetAlarmTypeEnum type;
    public String getTypeName() {
        return Optional.ofNullable(type).map(TargetAlarmTypeEnum::getName).orElse(null);
    }

    /**
     * RULE类型枚举: OR-或, AND-且
     */
    private TargetAlarmRuleTypeEnum ruleType;
    public String getRuleTypeName() {
        return Optional.ofNullable(ruleType).map(TargetAlarmRuleTypeEnum::getName).orElse(null);
    }

    /**
     * 规则列表
     */
    private List<TargetAlarmRuleDTO> rules;

    /**
     * js脚本内容
     * 形式如: function transform(data) { return true}
     * 入参必须为object - 对应指标库表的某一条数据, 返回值为boolean
     */
    private String script;

    /**
     * 告警相关信息 后端copy用
     */
    private String alarmDetails;

    /**
     * 告警相关信息 前端用
     */
    private List<String> alarmDetailList;

}
