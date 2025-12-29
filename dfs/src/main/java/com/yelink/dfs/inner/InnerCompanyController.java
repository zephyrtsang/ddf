package com.yelink.dfs.inner;

import com.yelink.dfs.entity.model.CompanyEntity;
import com.yelink.dfs.service.model.CompanyService;
import com.yelink.dfscommon.api.dfs.CompanyInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/9/1 19:15
 */
@AllArgsConstructor
@RestController
public class InnerCompanyController implements CompanyInterface {

    private final CompanyService companyService;

    @Override
    public ResponseData selectAll() {
        List<CompanyEntity> list = companyService.list();
        return ResponseData.success(list);
    }
}
