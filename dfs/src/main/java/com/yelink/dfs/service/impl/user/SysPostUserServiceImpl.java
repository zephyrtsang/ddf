package com.yelink.dfs.service.impl.user;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.user.SysPostUserMapper;
import com.yelink.dfs.service.user.SysPostUserService;
import com.yelink.dfscommon.entity.dfs.SysPostUserEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
@Service
@AllArgsConstructor
public class SysPostUserServiceImpl extends ServiceImpl<SysPostUserMapper, SysPostUserEntity> implements SysPostUserService {

    private SysPostUserMapper sysPostUserMapper;

    @Override
    public Map<String, SysPostUserEntity> getPostNameMap(List<String> userNames) {
        return sysPostUserMapper.getPostNameList(userNames).stream().collect(Collectors.toMap(SysPostUserEntity::getUserName, entity -> entity));
    }
}
