package com.yelink.dfs.inner;

import com.yelink.dfs.service.model.AreaService;
import com.yelink.dfscommon.api.dfs.AreaInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author sunwu
 * @Date 2022/9/1 19:15
 */
@AllArgsConstructor
@RestController
public class InnerAreaController implements AreaInterface {

    private final AreaService areaService;

    @Override
    public ResponseData getList() {
        return ResponseData.success(areaService.list());
    }
}
