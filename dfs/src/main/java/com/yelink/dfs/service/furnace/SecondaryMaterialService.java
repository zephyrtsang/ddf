package com.yelink.dfs.service.furnace;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.furnace.SecondaryMaterialEntity;
import com.yelink.dfs.entity.furnace.dto.LaboratoryReportAndMaterialDto;
import com.yelink.dfs.entity.furnace.dto.LaboratoryReportDto;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-03 16:11
 */
public interface SecondaryMaterialService extends IService<SecondaryMaterialEntity> {

    /**
     * 获取最新一条化验信息
     *
     * @param
     * @return
     */
    LaboratoryReportAndMaterialDto getNewestTestAndMaterial(String furnaceCode, Integer fid);

    /**
     * 找到所有的化验信息
     *
     * @param furnaceCode
     * @param fid
     * @return
     */
    List<LaboratoryReportDto> getAllTestAndMaterial(String furnaceCode, Integer fid);

    /**
     * 确认辅料信息
     *
     * @param
     * @return
     */
    void confirmMaterialInfo(String furnaceCode, Integer fid, Integer sequence);

    /**
     * 刷新电子秤称重重量
     *
     * @param
     * @return
     */
    SecondaryMaterialEntity refreshWeigh(Integer id);

    /**
     * 确认添加辅料
     *
     * @param
     * @return
     */
    void confirmAddMaterial(Integer id);


    /**
     * 获取辅料信息详情
     *
     * @param
     * @return
     */
    SecondaryMaterialEntity getEntityById(Integer id);


    /**
     * 获取炉长确认后的辅料表
     *
     * @param
     * @return
     */
    List<SecondaryMaterialEntity> getConfirmMaterialByFurnace();

    /**
     * 精炼炉获取辅料信息
     * @param workOrderNumber
     * @param fid   电炉工位id
     * @param furnaceCode 炉次号
     * @param refiningFurnaceFid 精炼炉工位id
     * @return
     */
    List<SecondaryMaterialEntity> getMaterialListByWorkOrder(String workOrderNumber, Integer fid, String furnaceCode,Integer refiningFurnaceFid);

    /**
     * 辅料推送消息
     * @param dto
     */
    void submitMessage(LaboratoryReportAndMaterialDto dto, Integer fid,String furanceCode);
}
