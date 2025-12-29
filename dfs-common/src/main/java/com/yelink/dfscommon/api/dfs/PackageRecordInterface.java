package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.dfs.PackageRecordAddDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author sunwu
 * @Date 2023/4/19 10:09
 */
@FeignClient(value = "dfs", path = "/api")
public interface PackageRecordInterface {
    /**
     * 批量新增同一工单下的包装记录,
     *
     * @param batchAdds
     * @return
     */
    @PostMapping("/inner/package/record/batch/add")
    ResponseData batchAdd(@RequestBody List<PackageRecordAddDTO> batchAdds);

}
