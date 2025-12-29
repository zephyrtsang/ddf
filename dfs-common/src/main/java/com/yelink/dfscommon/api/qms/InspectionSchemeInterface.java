package com.yelink.dfscommon.api.qms;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.entity.qms.QualityInspectionSchemeEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zhuangwq
 * @description: 调用质量管理模块  统一接口
 * @time 2022/03/05
 */
@FeignClient(value = "qms", path = "/qms")
public interface InspectionSchemeInterface {

    /**
     * 通过物料id删除检测方案与物料的关联表数据
     *
     * @param id
     */
    @ExceptionCatch
    @RequestMapping("/inspection_scheme/remove/material/id")
    ResponseData removeRelatedMaterialByMaterialId(@RequestParam(value = "id") Integer id);

    /**
     * 通过物料更新检测方案
     *
     * @param inspectionSchemeEntity
     * @param materialId
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/inspection_scheme/update")
    ResponseData updateByMaterial(@RequestBody(required = false) QualityInspectionSchemeEntity inspectionSchemeEntity,
                                  @RequestParam Integer materialId);

    /**
     * 获取检验方案集合
     *
     * @param materialId 物料id
     */
    @ExceptionCatch
    @RequestMapping("/inspection_scheme/list")
    ResponseData getInspectionSchemeList(@RequestParam(value = "materialId") Integer materialId);

    /**
     * 获取保质期单位列表
     *
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/inner/unit/list")
     ResponseData getComparatorList();


    /**
     * 获取所有生效的检验方案
     *
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/inner/released/list")
     ResponseData getReleasedSchemeList();

    /**
     * 获取所有生效和创建的检验方案
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/inner/released/and/create/list")
    ResponseData getReleasedAndCreateSchemeList(@RequestParam(value = "qualityInspectionSchemeNames", required = false) String qualityInspectionSchemeNames);

}

