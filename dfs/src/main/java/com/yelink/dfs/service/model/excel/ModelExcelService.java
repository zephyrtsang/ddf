package com.yelink.dfs.service.model.excel;

import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author idea
 */
public interface ModelExcelService {

    /**
     * sheet的名称
     * @return 名称
     */
    String sheetName();

    /**
     * 优先级，越小越优先
     * @return 优先级
     */
    int prior();

    /**
     * sheet页所处位置
     * @return 顺序
     */
    int sort();

    /**
     * 导入
     * @param file 文件
     * @return 日志
     */
    ExcelLogVO importData(MultipartFile file);

    /**
     * 导出的列表
     * @return 列表
     */
    List<?> exportList();

    /**
     * 导入导出的类
     * @return 类
     */
    Class<?> exportClass();

    /**
     * 打印日志的类
     * @return 类
     */
    Class<? extends BaseExcelImportDTO> logClass();

    /**
     * 该模块是否可用
     * @return 是否可用
     */
    default boolean enable() {
        return !this.getClass().isAnnotationPresent(Deprecated.class);
    }

    /**
     * 导出模板数据
     * @return  模板数据
     */
    default List<?> exportTemplate() {
        return exportList().stream().limit(1).collect(Collectors.toList());
    }
}
