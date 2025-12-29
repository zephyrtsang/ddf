package com.yelink.dfs.common;

import cn.hutool.core.collection.CollUtil;
import com.mysql.cj.exceptions.MysqlErrorNumbers;
import com.yelink.dfs.entity.common.DataDelVO;
import com.yelink.dfs.entity.common.DeleteRecordEntity;
import com.yelink.dfs.service.reset.ConfigMigrateService;
import com.yelink.dfscommon.dto.DataDelSchema;
import com.yelink.dfscommon.mapper.CommonMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.sql.SQLSyntaxErrorException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@ConditionalOnClass(RedisTemplate.class)
@Component
@Slf4j
public class CommonDeleteHandler {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private CommonMapper commonMapper;
    @Resource
    private ConfigMigrateService configMigrateService;
    @Resource
    private UserAuthenService userAuthenService;

    public String getRedisKey(List<DataDelSchema> originCheckers) {
        return "DEL_DATA:" + Math.abs(originCheckers.toString().hashCode());
    }

    private void setPercent(String redisKey, Object info) {
        redisTemplate.opsForValue().set(redisKey, info, 60, TimeUnit.MINUTES);
    }

    @Async
    public void doCheck(List<DataDelSchema> originCheckers) {
        String redisKey = getRedisKey(originCheckers);
        setPercent(redisKey, 0d);
        List<DataDelSchema> allCheckers = originCheckers.stream().filter(e -> CollUtil.isNotEmpty(e.getValues())).collect(Collectors.toList());
        // 按照数据库名分组
        Map<String, List<DataDelSchema>> dbGroup = allCheckers.stream().collect(Collectors.groupingBy(DataDelSchema::getTableSchema));
        int i = 0;
        for (Map.Entry<String, List<DataDelSchema>> dbGroupEntry : dbGroup.entrySet()) {
            String dbName = dbGroupEntry.getKey();
            List<DataDelSchema> checkers = dbGroupEntry.getValue();
            // 数据库不存在
            try {
                long countDb = commonMapper.countDb(dbName);
                if (countDb == 0) {
                    continue;
                }
            }catch (Exception e) {
                String errMsg = String.format("检查库[%s]遇到错误. ", dbName);
                log.error(errMsg + e.getMessage());
                // 用户查看
                setPercent(redisKey, errMsg + "请联系开发人员！");
                return;
            }
            for (DataDelSchema checker : checkers) {
                try {
                    long l = commonMapper.countData(checker);
                    if (l > 0) {
                        // 后台定位时查看
                        String err = String.format("关联表[%s]存在%s条数据, 无法变更为状态！", checker.getTableName(), l);
                        log.error(err);
                        // 用户查看
                        setPercent(redisKey, String.format("存在关联数据（%s）", checker.getTableNickName()));
                        return;
                    }
                } catch (Exception e) {
                    if( e instanceof BadSqlGrammarException) {
                        if(e.getCause() instanceof SQLSyntaxErrorException) {
                            SQLSyntaxErrorException cause = (SQLSyntaxErrorException) e.getCause();
                            // 表不存在
                            if(cause.getErrorCode() == MysqlErrorNumbers.ER_NO_SUCH_TABLE) {
                                log.warn(String.format("关联表[%s.%s]不存在, 本次跳过", dbName, checker.getTableName()));
                                continue;
                            }
                            // 字段不存在
                            if(cause.getErrorCode() == MysqlErrorNumbers.ER_BAD_FIELD_ERROR) {
                                log.warn(String.format("关联表[%s.%s]的字段[%s]不存在, 本次跳过", dbName, checker.getTableName(), checker.getColumnName()));
                                continue;
                            }
                        }
                    }
                    // 后台定位时查看
                    String errMsg = String.format("检查表[%s]遇到错误. ", checker.getTableName());
                    log.error(errMsg + e.getMessage() );
                    // 用户查看
                    setPercent(redisKey, errMsg + "请联系开发人员！");
                    return;
                }
                double percent = (++i) / (double) allCheckers.size() * 100;
                redisTemplate.opsForValue().set(redisKey, percent, 60, TimeUnit.MINUTES);
            }
        }
        setPercent(redisKey, 100);
    }

    public void doDelete(List<DataDelSchema> originDeletes) {
        List<DataDelSchema> deletes = originDeletes.stream().filter(e -> CollUtil.isNotEmpty(e.getValues())).collect(Collectors.toList());
        for (DataDelSchema delete : deletes) {
            commonMapper.deleteDate(delete);
        }
    }
    public DataDelVO buildDeleteRecord(List<DataDelSchema> originDeletes) {
        // 基础赋值数据
        Date now = new Date();
        String username = userAuthenService.getUsername();
        List<DeleteRecordEntity> deleteRecords = new ArrayList<>();
        List<DataDelSchema> lastDeletes = new ArrayList<>();
        // 过滤无效数据
        List<DataDelSchema> allDeletes = originDeletes.stream().filter(e -> CollUtil.isNotEmpty(e.getValues())).collect(Collectors.toList());
        // 按照数据库名分组
        Map<String, List<DataDelSchema>> dbGroup = allDeletes.stream().collect(Collectors.groupingBy(DataDelSchema::getTableSchema));
        for (Map.Entry<String, List<DataDelSchema>> dbGroupEntry : dbGroup.entrySet()) {
            String dbName = dbGroupEntry.getKey();
            // 数据库不存在
            long countDb = commonMapper.countDb(dbName);
            if(countDb == 0) {
                continue;
            }
            List<DataDelSchema> deletes = dbGroupEntry.getValue();
            for (DataDelSchema delete : deletes) {
                // 数据行
                List<Map<String, Object>> tableRows;
                try {
                    tableRows = commonMapper.listData(delete);
                }catch (BadSqlGrammarException e) {
                    if(e.getCause() instanceof SQLSyntaxErrorException) {
                        SQLSyntaxErrorException cause = (SQLSyntaxErrorException) e.getCause();
                        // 表不存在
                        if(cause.getErrorCode() == MysqlErrorNumbers.ER_NO_SUCH_TABLE) {
                            log.warn(String.format("基础表[%s.%s]不存在, 本次跳过", dbName, delete.getTableName()));
                            continue;
                        }
                        // 字段不存在
                        if(cause.getErrorCode() == MysqlErrorNumbers.ER_BAD_FIELD_ERROR) {
                            log.warn(String.format("基础表[%s.%s]的字段[%s]不存在, 本次跳过", dbName, delete.getTableName(), delete.getColumnName()));
                            continue;
                        }
                    }
                    throw e;
                }
                if(CollUtil.isEmpty(tableRows)) {
                    continue;
                }
                // 构建insert sql
                StringBuilder sqlBuilder = new StringBuilder();
                configMigrateService.buildInsertSql(sqlBuilder, delete.getTableSchema() + "." + delete.getTableName(), tableRows);
                deleteRecords.add(DeleteRecordEntity.builder()
                        .tableSource(delete.getTableSchema())
                        .tableName(delete.getTableName())
                        .jsonData(sqlBuilder.toString())
                        .createTime(now)
                        .createBy(username)
                        .build()
                );
                lastDeletes.add(delete);
            }
        }
        return DataDelVO.builder().deleteRecords(deleteRecords).lastDeletes(lastDeletes).build();
    }

    /**
     * 校验进度
     *
     * @param key redisKey
     * @return 正常是0~100, 异常是字符串（报错信息）
     */
    public Object checkProgress(String key) {
        return redisTemplate.opsForValue().get(key);
    }
}
