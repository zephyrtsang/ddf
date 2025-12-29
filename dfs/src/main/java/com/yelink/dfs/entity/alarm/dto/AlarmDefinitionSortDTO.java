package com.yelink.dfs.entity.alarm.dto;

import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yangyang
 * @Description 校验数据合法性
 * @Date 2021/11/3 19:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AlarmDefinitionSortDTO {

    /**
     * 合法数据
     */
    private List<AlarmDefinitionExcelDTO> legalList;
    /**
     * 已有数据
     */
    private List<AlarmDefinitionEntity> existedList;
    /**
     * 不合法数据
     */
    private List<AlarmDefinitionExcelDTO> illegalList;
}
