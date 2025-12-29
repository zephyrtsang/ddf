package com.yelink.dfs.inner;

import com.yelink.dfs.service.code.IdentityCardCodeService;
import com.yelink.dfscommon.api.dfs.IdentityCardCodeInterface;
import com.yelink.dfscommon.dto.dfs.IdentityCardCodeDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.IdentityCardCodeEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author sunwu
 * @Date 2022/9/6 17:33
 */
@AllArgsConstructor
@RestController
public class InnerIdentityCardCodeController implements IdentityCardCodeInterface {

    private IdentityCardCodeService identityCardCodeService;

    @Override
    public ResponseData getEntity(String code) {
        return ResponseData.success(identityCardCodeService.lambdaQuery().eq(IdentityCardCodeEntity::getCode, code).one());
    }

    @Override
    public ResponseData bind(IdentityCardCodeDTO dto) {
        identityCardCodeService.bind(dto);
        return ResponseData.success();
    }
}
