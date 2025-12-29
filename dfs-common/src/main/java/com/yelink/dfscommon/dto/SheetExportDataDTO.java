package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2023/1/7 15:16
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SheetExportDataDTO {
    private String sheetName;
    private String fullPathCode;
    private Class<?> tClass;
    private List<?> data;
}
