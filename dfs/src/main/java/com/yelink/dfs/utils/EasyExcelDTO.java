package com.yelink.dfs.utils;

import com.alibaba.excel.annotation.ExcelIgnore;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author yejiarun
 * @description:
 * @date 2022/9/21 14:58
 */
@Data
public class EasyExcelDTO {
    @ExcelIgnore
    private String sheetName;

    @ExcelIgnore
    private Integer rowIndex;
    @ExcelIgnore
    private String reason;
    /**
     * 该条数据是否打印日志，且数据能够保存成功( 用于处理极个别需要日志但是需要保存成功的数据 )
     */
    @ExcelIgnore
    private Boolean isSaveSuccessWhenHasReason;

    public static  <T extends EasyExcelDTO> String getLogString(List<T> list, int rowStartIndex) {
        if (CollectionUtils.isEmpty(list)) {
            return "";
        }
        String separator = "--";
        AtomicInteger index = new AtomicInteger(rowStartIndex-1);
        return list.stream()
                .map(o -> {
                    index.getAndIncrement();
                    return (StringUtils.isBlank(o.getReason()) || (Objects.nonNull(o.getIsSaveSuccessWhenHasReason()) && o.getIsSaveSuccessWhenHasReason()) ? "OK" : "NOK")
                            + separator + (index)
                            + (StringUtils.isBlank(o.getReason()) ? "" : separator + o.getReason());
        }).collect(Collectors.joining("\n"));
    }
}
