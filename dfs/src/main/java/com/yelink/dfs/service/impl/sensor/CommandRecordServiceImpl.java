package com.yelink.dfs.service.impl.sensor;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.sensor.CommandRecordEntity;
import com.yelink.dfs.mapper.sensor.CommandRecordMapper;
import com.yelink.dfs.service.sensor.CommandRecordService;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-15 19:30
 */
@Service
public class CommandRecordServiceImpl extends ServiceImpl<CommandRecordMapper, CommandRecordEntity> implements CommandRecordService {

}
