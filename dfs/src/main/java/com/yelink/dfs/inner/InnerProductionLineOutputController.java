package com.yelink.dfs.inner;

import com.yelink.dfs.entity.screen.vo.ProductionLineOutputVO;
import com.yelink.dfs.service.screen.ProductionLineOutputService;
import com.yelink.dfscommon.api.dfs.ProductionLineOutputInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author liangyurong
 * @date 2022-08-11
 */
@AllArgsConstructor
@RestController
@Slf4j
public class InnerProductionLineOutputController implements ProductionLineOutputInterface {


    private ProductionLineOutputService productionLineOutputService;

    @Override
    public ResponseData getLineInfo(Integer gid, String startDate, String endDate) {
        // 根据gid查询某车间的所有产线
        List<ProductionLineOutputVO> list = productionLineOutputService.getByGid(gid, startDate, endDate);
        return ResponseData.success(list);
    }


}
