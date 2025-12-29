package com.yelink.dfs.inner;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.terminal.SysPadEntity;
import com.yelink.dfs.service.terminal.SysPadService;
import com.yelink.dfscommon.api.dfs.SysPadInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author xiong
 * @Date 2022/1/7 12:01
 */
@AllArgsConstructor
@RestController
public class InnerSysPadController extends BaseController implements SysPadInterface {

    private SysPadService sysPadService;

    @Override
    public ResponseData getPadName(String mac) {
        QueryWrapper<SysPadEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysPadEntity::getMac, mac);
        SysPadEntity sysPadEntity = sysPadService.getOne(queryWrapper);
        if (sysPadEntity != null) {
            return ResponseData.success(sysPadEntity.getName());
        }
        return ResponseData.success();
    }
}
