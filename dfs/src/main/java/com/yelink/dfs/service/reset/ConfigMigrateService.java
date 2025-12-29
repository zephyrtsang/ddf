package com.yelink.dfs.service.reset;

import com.yelink.dfscommon.dto.ImportProgressDTO;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @author wuzhipan
 * @Date 2023-10-11 20:01
 */
public interface ConfigMigrateService {

    void export(String codes, HttpServletResponse response, String nickname) throws IOException;

    void sycImport(String originalFilename, byte[] bytes);

    ImportProgressDTO importProgress();

    void buildInsertSql(StringBuilder sqlBuilder, String tableName, List<Map<String, Object>> tableData);

}
