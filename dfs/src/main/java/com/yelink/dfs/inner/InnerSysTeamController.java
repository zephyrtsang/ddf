package com.yelink.dfs.inner;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfscommon.api.dfs.SysTeamInterface;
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
public class InnerSysTeamController extends BaseController implements SysTeamInterface {

    SysTeamService sysTeamService;

    @Override
    public ResponseData getTeamListByIds(List<Integer> teamIds) {
        return success(sysTeamService.listByIds(teamIds));
    }

    @Override
    public ResponseData getTeamById(Integer teamId) {
        return success(sysTeamService.getById(teamId));
    }
}
