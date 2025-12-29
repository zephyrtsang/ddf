package com.yelink.dfs.inner;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfscommon.api.dfs.WorkCenterInterface;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/8
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerWorkCenterController extends BaseController implements WorkCenterInterface {

    private WorkCenterService workCenterService;

    @Override
    public ResponseData getWorkCenterById(Integer id) {
        return success(workCenterService.getById(id));
    }

    @Override
    public ResponseData getDetailById(Integer id) {
        return success(workCenterService.detail(id));
    }

    @Override
    public ResponseData listByType(String type) {
        List<WorkCenterEntity> list = workCenterService.lambdaQuery()
                .select(WorkCenterEntity::getId)
                .eq(WorkCenterEntity::getType, type)
                .list();
        return success(list);
    }

    @Override
    public ResponseData getWithBasicUnits(Integer workCenterId, String craftProcedureIds) {
        return success(workCenterService.getWithBasicUnits(workCenterId, craftProcedureIds));
    }
}
