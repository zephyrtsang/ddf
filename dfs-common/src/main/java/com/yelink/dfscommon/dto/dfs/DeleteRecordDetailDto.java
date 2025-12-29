package com.yelink.dfscommon.dto.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author xiong
 * @Date 2021/9/17 15:06
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DeleteRecordDetailDto {

    /**
     * 单据号
     */
    private String orderNumber;

    /**
     * 单据类型
     */
    private String orderType;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
