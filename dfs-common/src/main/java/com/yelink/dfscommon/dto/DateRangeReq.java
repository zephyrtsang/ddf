package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/6/29 20:36
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DateRangeReq implements Serializable {
    private Date start1;
    private Date end1;

    private Date start2;
    private Date end2;
}
