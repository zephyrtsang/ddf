package com.yelink.dfs.inner;

import com.yelink.dfscommon.api.dfs.UnitInterface;
import com.yelink.dfscommon.common.unit.service.UnitService;
import com.yelink.dfscommon.pojo.ResponseData;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部调用接口
 * @author shiqidi
 */
@Slf4j
@RestController
public class InnerUnitController implements UnitInterface {

    @Resource
    private UnitService unitService;

    @Override
    public ResponseData queryByMaterial(String materialCode) {
        return ResponseData.success(unitService.queryUnitByMaterialCode(materialCode));
    }

    @Override
    public ResponseData queryByUnit(String unitCode) {
        return ResponseData.success(unitService.queryUnitByUnitCode(unitCode));
    }
}
