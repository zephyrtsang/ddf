package com.yelink.dfs.entity.model.vo;

import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@ToString
public class ExcelLogVO {

    @Getter
    private Integer failCount;

    @Getter
    private Integer successCount;

    /**
     * 本来是给前端看的，目前好像没啥用了
     */
    @Getter
    private String errMsg;

    /**
     * 1. 最终导入时采用的数据
     * 2. 每一行的结果都会放在该集合的元素里面, 保存日志文件时最终会转换成{@link ExcelLogVO#clazz}
     */
    @Getter
    @Setter
    private List<?> importData;

    /**
     * 传递的：
     * 导出的日志类。由于该类不一定与 Excel{XXX}DTO 字段保持一致（导入时存在别名），故隔离开
     */
    @Getter
    @Setter
    private Class<? extends BaseExcelImportDTO> clazz;

    /**
     * 传递的：sheet名
     */
    @Getter
    @Setter
    private String modelName;

    private ExcelLogVO(){}

    public static ExcelLogVO init(){
        ExcelLogVO vo = new ExcelLogVO();
        vo.failCount = 0;
        vo.successCount = 0;
        vo.errMsg = "";
        return vo;
    }
    public void addSuccess() {
        successCount++;
    }
    public void addFail() {
        failCount++;
    }
    public ExcelLogVO appendErr(String msg) {
        errMsg += msg;
        return this;
    }
}
