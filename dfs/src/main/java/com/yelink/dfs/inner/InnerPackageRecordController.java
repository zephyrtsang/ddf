package com.yelink.dfs.inner;

import com.yelink.dfs.service.management.PackageRecordService;
import com.yelink.dfscommon.api.dfs.PackageRecordInterface;
import com.yelink.dfscommon.dto.dfs.PackageRecordAddDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author sunwu
 * @Date 2023/4/19 10:18
 */
@Slf4j
@RestController
public class InnerPackageRecordController implements PackageRecordInterface {
    @Resource
    private PackageRecordService packageRecordService;

    @Override
    public ResponseData batchAdd(List<PackageRecordAddDTO> batchAdds) {
        packageRecordService.batchAdd(batchAdds);
        return ResponseData.success();
    }
}
