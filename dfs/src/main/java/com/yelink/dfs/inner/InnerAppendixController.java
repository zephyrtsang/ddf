package com.yelink.dfs.inner;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.common.AppendixService;
import com.yelink.dfscommon.api.dfs.AppendixInterface;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @Description: 调用附件dfs统一接口
 * @Author: SQ
 * @Date: 2022/4/15 14:33
 * @Version:1.0
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerAppendixController extends BaseController implements AppendixInterface {

    private AppendixService appendixService;


    @Override
    public ResponseData addAppendix(List<com.yelink.dfscommon.entity.AppendixEntity> list) {
        List<AppendixEntity> appendixEntities = JSON.parseArray(JSON.toJSONString(list), AppendixEntity.class);
        for (AppendixEntity appendixEntity : appendixEntities) {
            appendixEntity.setId(null);
            appendixEntity.setCreateTime(new Date());
            appendixEntity.setUpdateTime(new Date());
            appendixEntity.setCreateUser(getUsername());
            appendixEntity.setUpdateUser(getUsername());
            appendixEntity.setIsUsed(true);
        }
        appendixService.saveBatch(appendixEntities);
        return success(true);
    }

    @Override
    public ResponseData getFilesById(String id, String code) {
        List<AppendixEntity> appendixEntities = appendixService.getFilesById(code, id, null);
        return success(appendixEntities);
    }

    @Override
    public ResponseData deleteAppendix(String id, String code) {
        LambdaQueryWrapper<AppendixEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AppendixEntity::getRelateId, id)
                .eq(AppendixEntity::getType, code);
        appendixService.remove(queryWrapper);
        return success(true);
    }
}
