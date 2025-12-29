package com.yelink.dfs.service.maintain;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import com.yelink.dfs.entity.defect.dto.DefineBatchUpdateDTO;
import com.yelink.dfs.entity.maintain.MaintainDefineEntity;
import com.yelink.dfs.entity.maintain.dto.MaintainDefineExcelDTO;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:35
 */
public interface MaintainDefineService extends IService<MaintainDefineEntity> {

    Page<MaintainDefineEntity> getList(String maintainName, String maintainType, Integer current, Integer size, String states, String description);

    MaintainDefineEntity getDetailById(Integer defectId);

    void removeDefineById(Integer maintainId);

    /**
     * setDefect
     *
     * @param list
     */
    void setDefectByList(List<MaintainDefineEntity> list);

    void exportDefineList(String maintainName, String maintainType, HttpServletResponse response) throws IOException;

    List<MaintainDefineEntity> getReleasedList();

    JSONObject previewBeforeImport(MultipartFile file);

    void saveImport(List<MaintainDefineExcelDTO> dtos, String username);

    void addDefine(MaintainDefineEntity entity);

    void updateByMaintainId(MaintainDefineEntity entity);

    /**
     * 删除维修类型
     *
     * @param code
     */
    void removeMaintainTypeByCode(String code);
    /**
     * 保存并生效不良定义
     *
     * @param entity
     * @return
     */
    void addReleasedDefine(MaintainDefineEntity entity);
    /**
     * 批量编辑维修定义
     *
     * @param
     * @return
     */
    void batchUpdateDefine(DefineBatchUpdateDTO batchUpdateDTO);
}
