package com.yelink.fakedata.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @author xiong
 * @Date 2021/7/22 17:41
 */
@Builder
@Data
@AllArgsConstructor
public class ReportDTO {
    private Boolean alarm;
    private String ename;
    private String name;
    private String unit;
    private Double value;

}
