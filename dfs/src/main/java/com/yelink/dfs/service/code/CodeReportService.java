package com.yelink.dfs.service.code;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.code.CodeReportEntity;
import com.yelink.dfs.entity.reporter.dto.CodeReportAccessDTO;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
public interface CodeReportService extends IService<CodeReportEntity> {

    Map<String, Integer> accessQuantityMap(List<String> relationNumbers);

    Map<String, Integer> accessQuantityMap(CodeReportAccessDTO dto);

    void setAdditionInfo(List<CodeReportEntity> records, List<String> queryAddition);
}
