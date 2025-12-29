package com.yelink.dfs.entity.event.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/11/3 10:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PadTempDTO {


    private Integer eventDefinitionId;
    /**
     * 为移动端构造的对象
     */
    private List<EventDetailTempDTO> temps;

    private String userName;

}
