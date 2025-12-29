package com.yelink.dfscommon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @description: 数据库表
 * @author: zhuang
 * @create: 2021-04-25
 **/
@Data
public class CommonTableDTO {

    private String tableSchema;
    private String tableName;
    private String tableComment;
    private Integer tableRows;
    private Double dataLength;
    private Double indexLength;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    private String columnName;
    private String columnComment;

}
