package com.yelink.dfs.entity.alarm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 传给前端的表头信息
 * @Date 2021/11/3 17:41
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AlarmClassifyDescTitleDTO {
    private String name;
    private String TitleAlarmClassify;
}
