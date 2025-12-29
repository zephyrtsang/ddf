package com.yelink.dfs.inner;

import com.yelink.dfs.service.common.DictService;
import com.yelink.dfscommon.api.dfs.DictInterface;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author huangxiaocheng
 * @description: dict接口
 * @time 2021/7/9 12:01
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerDictController implements DictInterface {

    private DictService dictService;

    /**
     * 获取记录时间
     *
     * @return
     */
    @Override
    public ResponseData getRecordDate(@RequestParam("date") Long date) {
        return ResponseData.success(dictService.getRecordDate(new Date(date)).getTime());
    }

    @Override
    public ResponseData getBeginTimeByReportDate(@RequestParam Long time) {
        return ResponseData.success(dictService.getBeginTimeByReportDate(new Date(time)).getTime());

    }

    @Override
    public ResponseData getDayOutputBeginTime(Long time) {
        return ResponseData.success(dictService.getDayOutputBeginTime(new Date(time)).getTime());
    }

    @Override
    public ResponseData getDetail(@RequestParam Integer id) {
        return ResponseData.success(dictService.getById(id));
    }

    @Override
    public ResponseData getNameByCodeAndType(String code, String type) {
        String name = dictService.getNameByCodeAndType(code, type);
        return ResponseData.success(name);
    }

    @Override
    public ResponseData getOneByCondition(String code, String type, String name) {
        DictEntity dictEntity = dictService.lambdaQuery()
                .eq(StringUtils.isNotBlank(code), DictEntity::getCode, code)
                .eq(StringUtils.isNotBlank(type), DictEntity::getType, type)
                .eq(StringUtils.isNotBlank(name), DictEntity::getName, name)
                .one();
        return ResponseData.success(dictEntity);
    }

    @Override
    public ResponseData listByIds(@RequestParam String dictIds) {
        List<Integer> dictIdList = Arrays.stream(dictIds.split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        return ResponseData.success(dictService.listByIds(dictIdList));
    }

    @Override
    public ResponseData save(DictEntity entity) {
        dictService.save(entity);
        return ResponseData.success();
    }

    @Override
    public ResponseData update(DictEntity entity) {
        dictService.updateById(entity);
        return ResponseData.success();
    }

    @Override
    public ResponseData removeById(Integer id) {
        dictService.removeById(id);
        return ResponseData.success();
    }

    @Override
    public ResponseData getByType(String type) {
        DictEntity one = dictService.lambdaQuery().eq(DictEntity::getType, type).one();
        return ResponseData.success(one);
    }

    @Override
    public ResponseData listByType(String type) {
        return ResponseData.success(dictService.lambdaQuery().eq(DictEntity::getType, type).list());
    }


}
