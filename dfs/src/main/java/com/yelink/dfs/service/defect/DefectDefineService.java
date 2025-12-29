package com.yelink.dfs.service.defect;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import com.yelink.dfs.entity.defect.dto.DefectAppointNoticeDTO;
import com.yelink.dfs.entity.defect.dto.DefineBatchUpdateDTO;
import com.yelink.dfs.entity.maintain.dto.MaintainSchemePadDTO;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
public interface DefectDefineService extends IService<DefectDefineEntity> {

    /**
     * 获取列表
     *
     * @return
     */
    Page<DefectDefineEntity> getList(String defectName, String type, String start, String end, Integer current, Integer size,String states,String description,String maintainCodes,String maintainNames);

    /**
     * 获取定义详情
     *
     * @param defectId
     * @return
     */
    DefectDefineEntity getDetailById(Integer defectId);

    void defectAppointNotice(DefectAppointNoticeDTO params);

    /**
     * 添加定义
     *
     * @param entity
     */
    void addDefine(DefectDefineEntity entity);

    /**
     * 修改定义
     *
     * @param entity
     */
    void updateDefine(DefectDefineEntity entity);

    /**
     * 获取生效的定义
     *
     * @param defectCode
     * @param defectName
     * @return
     */
    List<DefectDefineEntity> getReleasedList(String defectCode, String defectName);

    /**
     * 删除定义
     *
     * @param defectId
     */
    void removeDefineById(Integer defectId);

    /**
     * setStateName
     *
     * @param list
     */
    void setNameByList(List<DefectDefineEntity> list);

    /**
     * setMaintain
     *
     * @param list
     */
    void setMaintainByList(List<DefectDefineEntity> list);
    /**
     * 导出定义
     *
     * @param defectName
     * @param defectType
     * @param start
     * @param end
     * @param response
     */
    void exportDefineList(String defectName, String defectType, String start, String end, HttpServletResponse response) throws IOException;

    /**
     * 删除不良类型
     *
     * @param code
     */
    void removeDefectTypeByCode(String code);

    /**
     * 根据不良，获取维修方案
     * @param defectId
     * @return
     */
    MaintainSchemePadDTO getMaintainSchemePad(Integer defectId);

    /**
     * 保存并生效不良定义
     *
     * @param entity
     * @return
     */
    void addReleasedDefine(DefectDefineEntity entity);

    /**
     * 批量编辑不良定义
     *
     * @param
     * @return
     */
    void batchUpdateDefine(DefineBatchUpdateDTO batchUpdateDTO);

    /**
     * 不良定义导入
     *
     * @param originalFilename
     * @param inputStream
     * @param username
     */
    void sycImportData(String originalFilename, InputStream inputStream, String username);
}
