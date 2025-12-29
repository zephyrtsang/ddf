package com.yelink.dfs.entity.target.dto;

import com.yelink.dfs.constant.target.TargetAlarmRuleTypeEnum;
import com.yelink.dfs.constant.target.TargetAlarmTypeEnum;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * 指标告警
 * @author shiqidi
 */
@Data
@ToString
public class TargetAlarmAddDTO {


    /**
     * 编码
     */
    @NotEmpty
    private String targetName;

    /**
     * 名称
     */
    @NotEmpty
    private String alarmDefinitionCode;


    @NotNull
    private TargetAlarmTypeEnum type;

    /**
     * RULE类型枚举: OR-或, AND-且
     */
    private TargetAlarmRuleTypeEnum ruleType;

    /**
     * 规则列表
     */
    @Valid
    private List<TargetAlarmRuleDTO> rules;


    /**
     * js脚本内容
     * 形式如: function transform(data) { return true}
     * 入参必须为object - 对应指标库表的某一条数据, 返回值为boolean
     */
    private String script;

    private List<String> alarmDetailList;

}
