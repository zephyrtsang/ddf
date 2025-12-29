package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedureProcessParameterEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
public interface ProcedureProcessParameterService extends IService<ProcedureProcessParameterEntity> {

    List<ProcedureProcessParameterEntity> getListByProcedureCode(Integer procedureId);

}
