package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.oplog.OpLogEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.filter.orm.search.AbstractModelWebSearchHandler;
import com.yelink.filter.service.CommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 操作日志搜索处理器
 *
 * @author cwp
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class OpLogSearchHandler extends AbstractModelWebSearchHandler<OpLogEntity, OpLogEntity> {

    private final CommonQueryService commonQueryService;
    private final SysUserService sysUserService;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.OP_LOG;
    }

    @Override
    public WebPageResult<OpLogEntity> doWebSearchRead(QueryDTO<?> queryDTO) {
        // 执行分页查询
        Page<OpLogEntity> opLogPage = commonQueryService.queryByConditions(getModelName(), queryDTO, OpLogEntity.class);
        // 填充用户姓名
        fillUserNicknames(opLogPage.getRecords());
        // 转换为 WebPageResult
        return JacksonUtil.convertMyPage(opLogPage, OpLogEntity.class);
    }

    /**
     * 填充用户姓名
     *
     * @param records 日志记录列表
     */
    private void fillUserNicknames(List<OpLogEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }

        try {
            // 1. 收集所有用户名（去重）
            List<String> usernames = records.stream().map(OpLogEntity::getUsername)
                    .filter(StringUtils::isNotBlank).distinct()
                    .collect(Collectors.toList());
            if (usernames.isEmpty()) {
                return;
            }
            // 2. 批量查询用户名和姓名的映射
            Map<String, String> usernameNicknameMap = sysUserService.getUserNameNickMap(usernames);

            // 3. 填充姓名到每条记录
            records.forEach(record -> {
                if (StringUtils.isNotBlank(record.getUsername())) {
                    String nickname = usernameNicknameMap.get(record.getUsername());
                    record.setNickname(nickname);
                }
            });

            log.debug("成功填充{}个用户的姓名信息", usernames.size());
        } catch (Exception e) {
            log.error("填充用户姓名失败", e);
        }
    }
}

