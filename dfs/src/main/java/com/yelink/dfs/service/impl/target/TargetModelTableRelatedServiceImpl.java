package com.yelink.dfs.service.impl.target;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetModelTableRelatedEntity;
import com.yelink.dfs.mapper.target.TargetModelMapper;
import com.yelink.dfs.mapper.target.TargetModelTableRelatedMapper;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.target.TargetModelTableRelatedService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-06 16:13
 */
@Service
@Slf4j
public class TargetModelTableRelatedServiceImpl extends ServiceImpl<TargetModelTableRelatedMapper, TargetModelTableRelatedEntity> implements TargetModelTableRelatedService {

}
