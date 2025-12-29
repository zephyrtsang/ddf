package com.yelink.dfs.service.common.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.common.config.dto.FileImportConfigEditDTO;
import com.yelink.dfs.mapper.common.FileImportConfigMapper;
import com.yelink.dfs.service.common.FileImportConfigService;
import com.yelink.dfscommon.constant.dfs.FileImportTypeEnum;
import com.yelink.dfscommon.entity.dfs.FileImportConfigEntity;
import lombok.AllArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class FileImportConfigServiceImpl extends ServiceImpl<FileImportConfigMapper, FileImportConfigEntity> implements FileImportConfigService, ApplicationRunner {

    @Override
    public void edit(List<FileImportConfigEditDTO> params) {
        Map<Boolean, List<FileImportTypeEnum>> groups = params.stream().collect(
                Collectors.groupingBy(
                        FileImportConfigEditDTO::getEnable,
                        Collectors.mapping(FileImportConfigEditDTO::getCode, Collectors.toList())
                )
        );
        groups.forEach((enable, list) -> this.lambdaUpdate().in(FileImportConfigEntity::getCode, list).set(FileImportConfigEntity::getEnable, enable).update());
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 删除脏数据
        lambdaUpdate().notIn(FileImportConfigEntity::getCode, Arrays.asList(FileImportTypeEnum.values())).remove();
        // 以枚举为标准
        List<FileImportConfigEntity> exists = this.list();
        Set<FileImportTypeEnum> existCodeSet = exists.stream().map(FileImportConfigEntity::getCode).collect(Collectors.toSet());
        // 需要添加的
        List<FileImportConfigEntity> news = Arrays.stream(FileImportTypeEnum.values())
                .filter(e -> !existCodeSet.contains(e))
                .map(e -> FileImportConfigEntity.builder().code(e).build())
                .collect(Collectors.toList());
        this.saveBatch(news);
    }
}
