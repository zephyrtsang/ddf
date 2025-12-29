package com.yelink.battery.utils;

import com.yelink.dfscommon.constant.ResponseException;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.util.Objects;

/**
 * @author sunwu
 * @Date 2023/3/28 18:59
 */
@Slf4j
public class ExcelUtils {

    private ExcelUtils(){}
    /**
     * 删除excel中某个sheet页
     *
     * @param removeSheetName 要删除sheet页的名称
     */
    public static void removeSheet(Workbook workbook, String removeSheetName) {
        // 删除原始数据sheet页
        Sheet sheet = workbook.getSheet(removeSheetName);
        if (Objects.isNull(sheet)) {
            log.error("模板中sheet页({})不存在", removeSheetName);
            throw new ResponseException("模板中sheet页(" + removeSheetName + ")不存在");
        }
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            Sheet temp = workbook.getSheetAt(i);
            if (removeSheetName.equals(temp.getSheetName())) {
                workbook.removeSheetAt(i);
                break;
            }
        }
    }
}
