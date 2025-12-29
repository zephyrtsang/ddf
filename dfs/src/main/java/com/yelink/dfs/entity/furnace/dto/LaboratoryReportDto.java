package com.yelink.dfs.entity.furnace.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author huangxiaocheng
 * @description: 返回前端的化验结果载体
 * @time 2021/8/4 15:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LaboratoryReportDto {
    /**
     * 序列号
     */
    private Integer sequence;

    /**
     * 提交时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date submissionTime;

    /**
     * 需要展示的元素列表
     */
    private List<String> elementList;

    /**
     * 化验值列表
     */
    private List<Map<String, Object>> valueList;


}
