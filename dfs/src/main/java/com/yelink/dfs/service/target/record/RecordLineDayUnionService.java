package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.record.RecordLineDayUnionEntity;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-26 10:56
 */
public interface RecordLineDayUnionService extends IService<RecordLineDayUnionEntity> {

    Page<RecordLineDayUnionEntity> getList(String start, String end, Integer current, Integer size);


    /**
     * 产线报表导出
     *
     * @param yearAndMonth
     * @param file
     * @return
     */
    Workbook exportListFile(String yearAndMonth, File file);

    /**
     * 产线报表导入模板
     *
     * @param file
     * @return
     */
    boolean importFile(MultipartFile file);

    /**
     * 查找产线导出模板
     *
     * @return
     */
    File existReportTemplate();

    /**
     * 根据产线id集合查询
     *
     * @param lineIds
     * @return
     */
    List<RecordLineDayUnionEntity> getByLineIds(List<Integer> lineIds);
}
