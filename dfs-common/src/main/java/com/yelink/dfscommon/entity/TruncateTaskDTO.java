package com.yelink.dfscommon.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author 截断表任务
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TruncateTaskDTO {

    /**
     * 任务关联的模块
     */
    private String module;
    /**
     * 表名 list
     */
    private List<String> tableList;

}
