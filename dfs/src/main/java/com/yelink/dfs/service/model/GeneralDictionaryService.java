package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.GeneralDictionaryEntity;

import java.util.List;


/**
 * @description:
 * @author: shuang
 * @time: 2020/12/7
 */
public interface GeneralDictionaryService extends IService<GeneralDictionaryEntity> {

    /**
     * 根据编码获取字典数据详情
     *
     * @param number
     * @return
     */
    GeneralDictionaryEntity selectByNumber(String number);

    /**
     * 根据父编码获取所有下一级编码列表
     *
     * @param number
     * @return
     */
    List<GeneralDictionaryEntity> listByParentNumber(String number);

    /**
     * 通过上一级数据编码获取所有下级编码以及更下级编码
     *
     * @param number
     * @return
     */
    List<GeneralDictionaryEntity> listAllByParentNumber(String number);

    /**
     * 获取工位图片
     *
     * @return
     */
    List<GeneralDictionaryEntity> facilityImgList();

    /**
     * 获取工位连接图片
     *
     * @return
     */
    List<GeneralDictionaryEntity> connectImgList();


}
