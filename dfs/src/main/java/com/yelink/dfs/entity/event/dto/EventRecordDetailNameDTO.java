package com.yelink.dfs.entity.event.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Date 2021/11/6 17:12
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class EventRecordDetailNameDTO {
    private String name;
    private String ename;
}
