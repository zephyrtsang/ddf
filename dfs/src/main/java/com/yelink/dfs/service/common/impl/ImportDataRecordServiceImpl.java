package com.yelink.dfs.service.common.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.common.ImportDataRecordVO;
import com.yelink.dfs.entity.common.ImportDataSelectDTO;
import com.yelink.dfs.mapper.common.ImportDataRecordMapper;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-03-15 16:21
 */
@Service
@AllArgsConstructor
public class ImportDataRecordServiceImpl extends ServiceImpl<ImportDataRecordMapper, ImportDataRecordEntity> implements ImportDataRecordService {
    private FastDfsClientService fastDfsClientService;
    private SysUserService sysUserService;
    private RedisTemplate redisTemplate;

    @Override
    public String writeLogData(String data, String username, String importFileName, String importType, Integer successNumber, Integer failNumber) {
        String url = fastDfsClientService.uploadFileByBytes(data.getBytes(), "txt", username);
        Date now = new Date();
        this.save(ImportDataRecordEntity.builder()
                .importFileName(importFileName)
                .importType(importType)
                .successNumber(successNumber)
                .failNumber(failNumber)
                .logUrl(url)
                .importTime(now)
                .operator(username)
                .createBy(username)
                .createTime(now)
                .build());
        return url;
    }

    @Override
    public Page<ImportDataRecordEntity> getList(String importType, String fileName, String startTime, String endTime, Integer current, Integer size) {
        LambdaQueryWrapper<ImportDataRecordEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(wrapper, ImportDataRecordEntity::getImportType, importType);
        WrapperUtil.like(wrapper, ImportDataRecordEntity::getImportFileName, fileName);
        if (StringUtils.isNotEmpty(startTime) && StringUtils.isNotEmpty(endTime)) {
            wrapper.between(ImportDataRecordEntity::getImportTime, startTime, endTime);
        }
        wrapper.orderByDesc(ImportDataRecordEntity::getCreateTime)
                .orderByDesc(ImportDataRecordEntity::getId);
        Page<ImportDataRecordEntity> page = new Page<>();
        if (current == null || size == null) {
            List<ImportDataRecordEntity> list = list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = page(new Page<>(current, size), wrapper);
        }
        List<ImportDataRecordEntity> records = page.getRecords();
        setName(records);
        return page;
    }

    @Override
    public Page<ImportDataRecordVO> getPage(ImportDataSelectDTO dto) {
        Page<ImportDataRecordVO> vos = JacksonUtil.convertPage(dto.buildPage(), ImportDataRecordVO.class);
        this.baseMapper.unionPage(vos, dto);
        return vos;
    }

    /**
     * 处理名称
     *
     * @param list
     */
    private void setName(List<ImportDataRecordEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<String> usernames = list.stream().map(ImportDataRecordEntity::getOperator).collect(Collectors.toList());
        Map<String, String> userNameNickMap = sysUserService.getUserNameNickMap(usernames);
        for (ImportDataRecordEntity record : list) {
            record.setImportTypeName(ImportTypeEnum.getNameByType(record.getImportType()));
            record.setOperatorName(userNameNickMap.get(record.getOperator()));
        }
    }


    @Override
    public byte[] getTheLatestLogFileByUrl(String importType, String url) {
        QueryWrapper<ImportDataRecordEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(ImportDataRecordEntity::getImportType, importType)
                .eq(ImportDataRecordEntity::getLogUrl, url)
                .orderByDesc(ImportDataRecordEntity::getImportTime)
                .orderByDesc(ImportDataRecordEntity::getId)
                .last("limit 1");
        ImportDataRecordEntity entity = this.getOne(wrapper);
        if (entity == null) {
            return null;
        }
        return fastDfsClientService.downloadFile(entity.getLogUrl());
    }

    @Override
    public void addImportProgress(String redisKey, String message, Double percent, boolean executionStatus, String url) {
        ImportProgressDTO build = ImportProgressDTO.builder()
                .executionDescription(message)
                .progress(percent)
                .executionStatus(executionStatus)
                .importUrl(url)
                .build();
        redisTemplate.opsForValue().set(redisKey, JSONObject.toJSONString(build), 10, TimeUnit.MINUTES);
    }
}
