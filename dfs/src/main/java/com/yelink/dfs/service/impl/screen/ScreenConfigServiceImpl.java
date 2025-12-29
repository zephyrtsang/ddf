package com.yelink.dfs.service.impl.screen;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.screen.ScreenConfigEntity;
import com.yelink.dfs.mapper.screen.ScreenConfigMapper;
import com.yelink.dfs.service.screen.ScreenConfigService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-09-08 19:01
 */
@Service
@AllArgsConstructor
public class ScreenConfigServiceImpl extends ServiceImpl<ScreenConfigMapper, ScreenConfigEntity> implements ScreenConfigService {

    private ScreenConfigMapper screenConfigMapper;

    @Override
    public Page<ScreenConfigEntity> getList(Integer current, Integer size) {
        return screenConfigMapper.selectPage(new Page<>(current, size), null);
    }
}
