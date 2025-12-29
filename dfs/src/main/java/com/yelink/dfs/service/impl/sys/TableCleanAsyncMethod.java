package com.yelink.dfs.service.impl.sys;

import com.yelink.dfs.constant.TableEnum;
import com.yelink.dfs.entity.sys.CleanableTableVo;
import com.yelink.dfs.mapper.sys.TableMapper;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zhuang
 * 异步方法需要单独放置，@Async注解才能生效
 * @Date 2021/4/25
 */
@Slf4j
@Service
@AllArgsConstructor
public class TableCleanAsyncMethod {

    private TableMapper tableMapper;
    private RedisTemplate<String, Object> redisTemplate;

    @Async
    public void cleanTable(String tableName, String time, String key) {
        try {
            // 判断是否为可清理的数据表
            List<CleanableTableVo> cleanableTableList = tableMapper.getCleanableTableList();
            List<String> list = cleanableTableList.stream().map(CleanableTableVo::getTableName).collect(Collectors.toList());
            if (!list.contains(tableName)) {
                throw new ResponseException(RespCodeEnum.EXIST_UNCLEAN_TABLE);
            }
            // 清除选定某个时间之前的所有数据
            // 相关数据表：dfs_operation_log、dfs_report_count、dfs_report_fac_state、dfs_sensor_record
            if (tableName.equals(TableEnum.DFS_OPERATION_LOG.getTableName()) ||
                    tableName.equals(TableEnum.DFS_REPORT_COUNT.getTableName()) ||
                    tableName.equals(TableEnum.DFS_REPORT_FAC_STATE.getTableName()) ||
                    tableName.equals(TableEnum.DFS_SENSOR_RECORD.getTableName())) {
                tableMapper.cleanDfsData(tableName, time);
            } else if (tableName.equals(TableEnum.DFS_ALARM_RECORD.getTableName())) {
                // 相关数据表：dfs_alarm_record
                tableMapper.cleanDfsAlarmRecordData(tableName, time);
            } else if (tableName.equals(TableEnum.DFS_NOTICE_RECORD.getTableName())) {
                // 相关数据表：dfs_notice_record
                tableMapper.cleanDfsNoticeRecordData(tableName, time);
            } else {
                // 相关数据表：dfs_record_*、dfs_quality
                tableMapper.cleanDfsRecordOrQualityData(tableName, time);
            }
            // 清空删除数据的空间
            tableMapper.cleanDfsDataSpace(tableName);
        } catch (Exception e) {
            log.error("清理数据删除失败", e);
            redisTemplate.delete(key);
        }
        // 执行完后，删除Redis中的key
        redisTemplate.delete(key);
    }

}
