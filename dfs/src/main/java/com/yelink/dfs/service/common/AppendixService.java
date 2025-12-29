package com.yelink.dfs.service.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.AppendixTypeEnum;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfscommon.entity.AppendixEntity;

import java.util.List;

/**
 * 附件service
 *
 * @author sq
 * @Date 2021-03-03 15:47
 */
public interface AppendixService extends IService<AppendixEntity> {

    /**
     * 根据Id获取附件
     *
     * @param fileName
     * @return
     */
    AppendixEntity get(String fileName, Integer id, String type);

    /**
     * 删除附件
     *
     * @param id
     */
    void deleteFile(Integer id);


    /**
     * 分页获取附件列表
     *
     * @param id
     * @param type
     * @param currentPage
     * @param pageSize
     * @return
     */
    Page<AppendixEntity> getFiles(String id, String type, Integer currentPage, Integer pageSize, boolean isUsed, Boolean isAsc);

    /**
     * 更改物料附件
     * @param materialEntity
     */
    void updateMaterialBatch(MaterialEntity materialEntity);

    /**
     * 查询code 相关的附件
     * @param code
     * @return
     */
    List<AppendixEntity> getFiles(String code,List<String> ids);

    /**
     * 根据code查询相关附件
     *
     * @param code
     * @param id
     * @param relateIds
     * @return
     */
    List<AppendixEntity> getFilesById(String code, String id, List<String> relateIds);



    /**
     * 通过关联的id查询文件信息 可模糊查询
     * @param type
     * @param name
     * @param relateIds
     * @return
     */
    List<AppendixEntity> getFileByTypeAndName(String type, String name, List<Integer> relateIds);

    /**
     * 获取关联的附件
     *
     * @param relateId
     * @param type
     * @return
     */
    List<AppendixEntity> listByRelateId(String relateId, String type);

    /**
     * 删除关联的附件, 并标记文件为弃用
     *
     * @param relateId
     * @param type
     * @return
     */
    boolean removeByRelateId(String relateId, String type);
    /**
     * 删除附件
     *
     * @param id 附件Id
     * @return
     */
    void deleteFileById(Integer id);

    /**
     * 更改附件信息
     *
     * @param bomEntity
     */
    void updateAppendix(BomEntity bomEntity);

    /**
     * 上传附件, 并标记url引用标记为true
     *
     * @param list
     * @param type
     * @param relateId
     * @param relateName
     * @param username
     */
    void addAppendix(List<AppendixEntity> list, AppendixTypeEnum type, String relateId, String relateName, String username);

    /**
     * 上传附件
     * @param
     * @return
     */
    void addAppendix(List<AppendixEntity> list, String username);

    /**
     * 发送物料附件上传通知
     *
     * @param materialEntity
     */
    void sendAddMsg(MaterialEntity materialEntity, List<AppendixEntity> list);

    /**
     * 发送物料附件删除通知
     *
     * @param materialEntity
     */
    void sendDeleteMsg(MaterialEntity materialEntity, List<AppendixEntity> list);

}
