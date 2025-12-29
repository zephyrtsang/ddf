package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 导入数据过程协议格式
 * @author xiong
 * @Date 2022/3/18 17:07
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EasyExcelDataDTO {
    List<?> excelDataList;

    Class<?> headerClass;

    String sheetName;

}
