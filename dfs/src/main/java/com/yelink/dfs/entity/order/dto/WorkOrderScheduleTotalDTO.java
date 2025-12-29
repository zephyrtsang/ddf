package com.yelink.dfs.entity.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 用于工单查询条件的对象
 *
 * @author xiong
 * @Date 2021/12/10 11:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderScheduleTotalDTO {
    Integer id;
    Integer workCenterId;
    String name;
    String code;
    String type;
    List<WorkOrderScheduleDTO> workOrderScheduleDTOList;
    Integer priority;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    Date endTime;
}
