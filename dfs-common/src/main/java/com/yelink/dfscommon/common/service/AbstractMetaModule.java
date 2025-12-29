package com.yelink.dfscommon.common.service;


import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.entity.TruncateTaskDTO;
import com.yelink.dfscommon.entity.TruncateTaskProgress;
import com.yelink.dfscommon.mapper.CommonMapper;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.BadSqlGrammarException;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author idea
 */
@Slf4j
public abstract class AbstractMetaModule implements MetaModule{

    @Resource
    private CommonMapper commonMapper;

    @Resource
    private RedisTemplate<String, TruncateTaskProgress> redisTemplate;

    /**
     * 用于首次通讯使用
     */
    @Override
    public ResponseData ping() {
        return ResponseData.success();
    }

    @Override
    public ResponseData getModuleTableList() {
        return ResponseData.success(commonMapper.allTable());
    }

    @Override
    public ResponseData truncateTable(TruncateTaskDTO dto) {
        String moduleName = dto.getModule();
        List<String> tableList = dto.getTableList();

        TruncateTaskProgress progress = TruncateTaskProgress.builder()
                .module(moduleName)
                .totalNum(tableList.size())
                .finished(false)
                .build();
        for(int i = 0; i < tableList.size(); i ++) {
            String tableName = tableList.get(i);
            progress.setCurNum(i + 1);
            progress.setCurTable(tableName);
            try {
                updateProgress(moduleName, progress);
                commonMapper.truncateTable(tableName);
            }catch (BadSqlGrammarException e) {
                log.error("不存在表名：{}", tableName);
            }
        }
        progress.setFinished(true);
        updateProgress(moduleName, progress);
        return ResponseData.success();
    }

    private void updateProgress(String moduleName, TruncateTaskProgress progress) {
        redisTemplate.opsForHash().put(RedisKeyPrefix.TRUNCATE_TASK, moduleName, progress);
        redisTemplate.expire(RedisKeyPrefix.TRUNCATE_TASK, 5, TimeUnit.MINUTES);
    }


    @Override
    public ResponseData getTruncateTaskProgress(String moduleName) {
        return ResponseData.success(redisTemplate.opsForHash().get(RedisKeyPrefix.TRUNCATE_TASK, moduleName));
    }

}
