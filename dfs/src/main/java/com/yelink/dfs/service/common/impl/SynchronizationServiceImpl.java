package com.yelink.dfs.service.common.impl;

import com.yelink.dfs.entity.common.SynchronizationVo;
import com.yelink.dfs.service.common.SynchronizationService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author xiong
 * @Date 2021/9/6 10:59
 */
@Slf4j
@Service
@AllArgsConstructor
public class SynchronizationServiceImpl implements SynchronizationService {
    private RedisTemplate<String, String> redisTemplate;
    private WorkPropertise workPropertise;
    private SysUserService sysUserService;
    private static final int EXPIRATION_TIME = 2;


    @Override
    public String addLock(SynchronizationVo vo, String username) {
        List<String> keyList = vo.getKeyList();
        String name = sysUserService.getNicknameByUsername(username);
        if (!CollectionUtils.isEmpty(keyList)) {
            for (String s : keyList) {
                String redisUserName = redisTemplate.opsForValue().get(s);
                if (StringUtils.isNotBlank(redisUserName) && name.equals(redisUserName)) {
                    this.releaseLock(vo);
                    // 加锁
                    Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(s, name, EXPIRATION_TIME, TimeUnit.MINUTES);
                    if (lockStatus == null || !lockStatus) {
                        return RespCodeEnum.PAGE_IN_OPERATION.getMsgDes() + " " + "操作人为：" + redisUserName;
                    }
                } else {
                    Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(s, name, EXPIRATION_TIME, TimeUnit.MINUTES);
                    if (lockStatus == null || !lockStatus) {
                        return RespCodeEnum.PAGE_IN_OPERATION.getMsgDes() + " " + "操作人为：" + redisUserName;
                    }
                }
            }
        }
        return null;
    }

    @Override
    public boolean releaseLock(SynchronizationVo vo) {
        List<String> keyList = vo.getKeyList();
        if (CollectionUtils.isEmpty(keyList)) {
            return false;
        }
        redisTemplate.delete(keyList);
        return true;
    }
}
