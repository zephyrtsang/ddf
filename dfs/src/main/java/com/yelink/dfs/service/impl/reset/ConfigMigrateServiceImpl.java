package com.yelink.dfs.service.impl.reset;

import cn.hutool.core.date.DateUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.reset.ConfigMigrateEnum;
import com.yelink.dfs.constant.reset.ConfigMigrateTableEnum;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.reset.ConfigMigrateService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author ：wuzhipan
 * @date ：Created in 2023/10/11 13:52
 * @description：project define
 * @modified By：
 * @version: 1.0$
 */
@Service
@Slf4j
public class ConfigMigrateServiceImpl implements ConfigMigrateService {

    @Resource
    @Lazy
    private JdbcTemplate jdbcTemplate;
    @Resource
    @Lazy
    private ImportProgressService importProgressService;
    @Resource
    private WorkPropertise workPropertise;

    public static final String INSERT = "insert";
    public static final Boolean IS_ENCRYPT = Boolean.TRUE;

    @Override
    public void export(String codes, HttpServletResponse response, String nickname) throws IOException {
        // 获取响应的输出流
        OutputStream out = response.getOutputStream();
        try {
            StringBuilder sqlBuilder = new StringBuilder();

            List<String> codeList = Arrays.stream(codes.split(Constant.SEP)).collect(Collectors.toList());
            for (String code : codeList) {
                List<ConfigMigrateTableEnum> tables = ConfigMigrateTableEnum.getTables(Stream.of(code).collect(Collectors.toList()));
                for (int i = 0; i < tables.size(); i++) {
                    ConfigMigrateTableEnum config = tables.get(i);
                    try {
                        // 配置名称：-- 表单配置
                        if (i == 0) {
                            String name = ConfigMigrateEnum.getNameByCode(tables.get(0).getCode());
                            sqlBuilder.append("\n").append("-- ").append(name).append("\n");
                        }
                        // 表名：-- dfs_form_field_config
                        sqlBuilder.append("-- ").append(config.getTableName()).append("\n");
                        if (INSERT.equals(config.getOperate())) {
                            downloadTableToInsert(config, sqlBuilder);
                        } else {
                            downloadTableToUpdate(config, sqlBuilder);
                        }
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            response.setContentType("application/octet-stream");
            response.setCharacterEncoding("UTF-8");
            String fileName = DateUtil.now() + ".txt";
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");

            byte[] result;
            if (Boolean.TRUE.equals(IS_ENCRYPT)) {
                //加密解密使用同一个key即可
                AES aes = SecureUtil.aes(workPropertise.getKcClientSecret().getBytes());
                // 加密
                result = aes.encrypt(sqlBuilder.toString().getBytes());
            } else {
                result = sqlBuilder.toString().getBytes();
            }

            // 将文件内容写入输出流
            out.write(result);

            // 刷新并关闭流
            out.flush();
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            IOUtils.closeQuietly(out);
        }
    }

    /**
     * 生成update语句
     *
     * @param config
     * @param sqlBuilder
     * @throws IOException
     */
    private void downloadTableToUpdate(ConfigMigrateTableEnum config, StringBuilder sqlBuilder) throws IOException {
        String tableName = config.getTableName();
        // 查询表数据
        String sql = "SELECT * FROM " + tableName;
        List<Map<String, Object>> tableData = jdbcTemplate.queryForList(sql);
        Set<String> uniqueKeys = Arrays.stream(config.getUniqueKey().split(Constant.SEP)).collect(Collectors.toSet());
        // 拼接SQL更新语句
        for (Map<String, Object> row : tableData) {
            StringBuilder updateBuilder = new StringBuilder();
            StringBuilder whereBuilder = new StringBuilder();

            for (Map.Entry<String, Object> entry : row.entrySet()) {
                StringBuilder valuesBuilder = new StringBuilder();
                String key = entry.getKey();
                // 主键跳过，不更新
                if (key.equals(config.getPrimaryKey())) {
                    continue;
                }
                valuesBuilder.append(key).append("=");
                // 拼接value sql
                appendValueSql(valuesBuilder, entry.getValue());
                updateBuilder.append(valuesBuilder);
                // 根据唯一键生成where条件
                if (uniqueKeys.contains(key)) {
                    whereBuilder.append(valuesBuilder);
                }
            }

            String updates = updateBuilder.substring(0, updateBuilder.length() - 2);
            String wheres = whereBuilder.substring(0, whereBuilder.length() - 2).replace(",", " AND");

            sqlBuilder.append("UPDATE ").append(tableName).append(" SET ").append(updates).append(" WHERE ")
                    .append(wheres).append(";\n");
        }
    }

    /**
     * 拼接value sql
     *
     * @param valuesBuilder
     * @param value
     */
    private void appendValueSql(StringBuilder valuesBuilder, Object value) {
        if (value instanceof String) {
            value = ((String) value).replace("\\", "\\\\");
            valuesBuilder.append("'").append(value).append("', ");
        } else if (value instanceof Date || value instanceof LocalDateTime || value instanceof LocalDate) {
            valuesBuilder.append("'").append(value).append("', ");
        } else {
            valuesBuilder.append(value).append(", ");
        }
    }

    /**
     * 生成insert语句
     *
     * @param config
     * @param sqlBuilder
     * @throws IOException
     */
    private void downloadTableToInsert(ConfigMigrateTableEnum config, StringBuilder sqlBuilder) throws IOException {
        String tableName = config.getTableName();
        // 清除旧数据
        sqlBuilder.append("TRUNCATE TABLE ").append(tableName).append(";\n");
        // 查询表数据
        String sql = "SELECT * FROM " + tableName;
        List<Map<String, Object>> tableData = jdbcTemplate.queryForList(sql);
        // 拼接SQL插入语句
        buildInsertSql(sqlBuilder, tableName, tableData);
    }

    @Override
    public void buildInsertSql(StringBuilder sqlBuilder, String tableName, List<Map<String, Object>> tableData) {
        for (Map<String, Object> row : tableData) {
            StringBuilder valuesBuilder = new StringBuilder();
            StringBuilder columnsBuilder = new StringBuilder();

            for (Map.Entry<String, Object> entry : row.entrySet()) {
                columnsBuilder.append(entry.getKey()).append(", ");
                // 拼接value sql
                appendValueSql(valuesBuilder, entry.getValue());
            }

            String columns = columnsBuilder.substring(0, columnsBuilder.length() - 2);
            String values = valuesBuilder.substring(0, valuesBuilder.length() - 2);

            sqlBuilder.append("INSERT INTO ").append(tableName).append(" (").append(columns).append(") VALUES (")
                    .append(values).append(");\n");
        }
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public void sycImport(String originalFilename, byte[] bytes) {
        final String lockKey = RedisKeyPrefix.CONFIG_MIGRATE_IMPORT_LOCK, importProgressKey = RedisKeyPrefix.CONFIG_MIGRATE_IMPORT_PROGRESS;
        //初始化锁 + 进度
        importProgressService.initLockProgress(lockKey, importProgressKey);
        try {
            String sql;
            if (Boolean.TRUE.equals(IS_ENCRYPT)) {
                // 解密
                //加密解密使用同一个key即可
                AES aes = SecureUtil.aes(workPropertise.getKcClientSecret().getBytes());
                byte[] decrypt = aes.decrypt(bytes);
                sql = new String(decrypt);
            } else {
                sql = new String(bytes);
            }

            //List<String> sqlList = Arrays.stream(sql.split(";")).collect(Collectors.toList());
            //List<List<String>> subs = ListUtils.partition(sqlList, 500);
            //for (List<String> temp : subs) {
            //    // 执行脚本
            //    jdbcTemplate.batchUpdate(temp.toArray(new String[0]));
            //}
            String[] statements = sql.split(";");
            int successCount = 0, failCount = 0, totalCount = statements.length;
            for (String statement : statements) {
                if (statement.trim().isEmpty()) {
                    continue;
                }
                // 执行脚本
                jdbcTemplate.update(statement);
                successCount++;
                importProgressService.updateProgress(importProgressKey, false, totalCount, successCount, 0, originalFilename);
            }
            importProgressService.updateProgress(importProgressKey, "", true, totalCount, successCount, failCount);
        } catch (Exception e) {
            importProgressService.updateProgress(importProgressKey, "配置导入错误，请检查文件", 0.0, true, "");
            log.warn("配置导入数据错误", e);
            // 手动触发事务回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        } finally {
            // 释放锁
            importProgressService.releaseLock(lockKey);
        }
    }

    @Override
    public ImportProgressDTO importProgress() {
        return importProgressService.importProgress(RedisKeyPrefix.CONFIG_MIGRATE_IMPORT_PROGRESS);
    }

}
