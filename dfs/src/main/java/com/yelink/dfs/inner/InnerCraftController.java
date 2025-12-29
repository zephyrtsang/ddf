package com.yelink.dfs.inner;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.product.CraftStateEnum;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.service.common.config.BusinessConfigService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfscommon.api.dfs.CraftInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author sunwu
 * @Date 2022/9/1 19:15
 */
@AllArgsConstructor
@RestController
public class InnerCraftController implements CraftInterface {
    private final CraftService craftService;
    private final BusinessConfigService businessConfigService;

    @Override
    public ResponseData getCraftById(Integer craftId) {
        CraftEntity craftEntity = craftService.getById(craftId);
        return ResponseData.success(craftEntity);
    }

    @Override
    public ResponseData getCraftByMaterialCode(String materialCode) {
        CraftEntity craftEntity = craftService.getCraftByMaterialCode(materialCode);
        return ResponseData.success(craftEntity);
    }

    @Override
    public ResponseData listCraftByCode(String materialCodes) {
        List<CraftEntity> list = new ArrayList<>();
        if (StringUtils.isNotBlank(materialCodes)) {
            List<String> codes = Arrays.stream(materialCodes.split(Constant.SEP)).collect(Collectors.toList());
            list = craftService.lambdaQuery()
                    .in(CraftEntity::getMaterialCode, codes)
                    .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
                    .list();
        }
        return ResponseData.success(list);
    }

    @Override
    public ResponseData listDefaultCraftByType(Collection<Integer> types) {
        return ResponseData.success(craftService.listDefaultCraftByType(types));
    }
}
