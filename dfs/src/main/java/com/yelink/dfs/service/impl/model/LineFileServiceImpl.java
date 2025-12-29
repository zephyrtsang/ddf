package com.yelink.dfs.service.impl.model;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.model.LineFileEntity;
import com.yelink.dfs.entity.product.dto.CraftFileDTO;
import com.yelink.dfs.mapper.model.LineFileMapper;
import com.yelink.dfs.service.model.LineFileService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author yangyang
 * @Date 2022/1/6 16:30
 */
@Slf4j
@Service
@AllArgsConstructor
public class LineFileServiceImpl extends ServiceImpl<LineFileMapper, LineFileEntity> implements LineFileService {

    private LineFileMapper lineFileMapper;

    @Override
    public List<LineFileEntity> getEntityByProductionLineId(Integer productionLineId) {
        QueryWrapper<LineFileEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(LineFileEntity::getProductionLineId, productionLineId);
        return this.list(wrapper);
    }

    @Override
    public List<CraftFileDTO> getLineFileByWorkNumber(Integer lineId, String fileName) {
        List<CraftFileDTO> craftFileDTOList;
        if (StringUtils.isBlank(fileName)) {
            //查询工单对应的产线下的产线附件
            craftFileDTOList = getLineFiles(lineId);
        } else {
            //模糊查询
            craftFileDTOList = search(fileName, getLineFiles(lineId));
        }
        return craftFileDTOList;
    }

    /**
     * 根据文件名称进行模糊查询
     *
     * @param name
     * @param list
     * @return
     */
    private List<CraftFileDTO> search(String name, List<CraftFileDTO> list) {
        List<CraftFileDTO> results = new ArrayList<>();
        Pattern pattern = Pattern.compile(name);
        for (CraftFileDTO craftFileDTO : list) {
            Matcher matcher = pattern.matcher(craftFileDTO.getName());
            //可以进行模糊查询
            if (matcher.find()) {
                results.add(craftFileDTO);
            }
        }
        return results;
    }

    /**
     * 查询工单对应的产线下的产线附件
     *
     * @param lineId
     * @return
     */
    private List<CraftFileDTO> getLineFiles(Integer lineId) {
        List<CraftFileDTO> lineFileEntityLists = new ArrayList<>();
        //获取产线文件列表,通过产线id查找
        List<LineFileEntity> lineFileEntityList = getLineFileListByLineId(lineId);
        if (!CollectionUtils.isEmpty(lineFileEntityList)) {
            List<CraftFileDTO> collect = lineFileEntityList.stream()
                    .map(lineFileEntity -> CraftFileDTO.builder().name(lineFileEntity.getFileName()).url(lineFileEntity.getFile()).build()).collect(Collectors.toList());
            lineFileEntityLists.addAll(collect);
        }
        return lineFileEntityLists;
    }

    /**
     * 获取产线文件列表,通过产线id查找(最新上传的文件)
     *
     * @param lineId
     * @return
     */
    private List<LineFileEntity> getLineFileListByLineId(Integer lineId) {
        QueryWrapper<LineFileEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(LineFileEntity::getProductionLineId, lineId)
        .orderByDesc(LineFileEntity::getUploadFileTime)
        .orderByDesc(LineFileEntity::getId).last("limit 1");
        return lineFileMapper.selectList(queryWrapper);
    }
}
