package com.yelink.dfs.entity.event.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * @Date 2021/11/3 10:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class EventDetailAddDTO {
    private String ename;
    private String code;
    private String name;
    private Integer id;

}
