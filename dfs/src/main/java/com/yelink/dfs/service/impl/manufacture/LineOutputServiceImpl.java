package com.yelink.dfs.service.impl.manufacture;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.manufacture.LineOutputEntity;
import com.yelink.dfs.mapper.manufacture.LineOutputMapper;
import com.yelink.dfs.service.manufacture.LineOutputService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-01-18 16:26
 */
@Slf4j
@Service
@EnableScheduling
@AllArgsConstructor
public class LineOutputServiceImpl extends ServiceImpl<LineOutputMapper, LineOutputEntity> implements LineOutputService {





}
