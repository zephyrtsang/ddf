package com.yelink.dfs.inner;


import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.service.product.ProcedureService;
import com.yelink.dfscommon.api.dfs.ProcedureInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

/**
 * @author sunwu
 * @Date 2022/9/1 20:21
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerProcedureController implements ProcedureInterface {


    private final ProcedureService procedureService;


    @Override
    public ResponseData listByNames(List<String> names) {
        List<ProcedureEntity> procedures = CollUtil.isEmpty(names) ? Collections.emptyList() : procedureService.lambdaQuery().in(ProcedureEntity::getName, names).list();
        return ResponseData.success(procedures);
    }
}
