package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.ProcedureDefInspectionConfigEntity;
import com.yelink.dfs.mapper.product.ProcedureDefInspectionConfigMapper;
import com.yelink.dfs.service.product.ProcedureDefInspectionConfigService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
@Slf4j
@Service
@AllArgsConstructor
public class ProcedureDefInspectionConfigServiceImpl extends ServiceImpl<ProcedureDefInspectionConfigMapper, ProcedureDefInspectionConfigEntity> implements ProcedureDefInspectionConfigService {
}
