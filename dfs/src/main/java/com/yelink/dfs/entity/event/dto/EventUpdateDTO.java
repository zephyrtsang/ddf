package com.yelink.dfs.entity.event.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 异常管理: 事件小程序上报
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = false)
public class EventUpdateDTO extends EventInsertDTO{

    @NotNull
    private Integer id;

}
