package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.dfs.DefectRecordDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 不良定义接口
 *
 * @author
 * @Date 2022/9/1 19:14
 */
@FeignClient(value = "dfs", path = "/api")
public interface DefectInterface {

    /**
     * 通过ids获取不良定义集合
     *
     * @param defectIds
     * @return
     */
    @RequestMapping(value = "/inner/defect/define/list", method = RequestMethod.POST)
    ResponseData listByIds(@RequestBody List<Integer> defectIds);

    @RequestMapping(value = "/inner/defect/define/list-all", method = RequestMethod.POST)
    ResponseData list();

    /**
     * 通过不良code,查询不良定义列表
     * @param defectCodes
     * @return
     */
    @RequestMapping(value = "/inner/list/define", method = RequestMethod.POST)
    ResponseData listByCodes(@RequestBody List<String> defectCodes);

    /**
     * 通过id获取不良定义
     *
     * @param defectId
     * @return
     */
    @RequestMapping(value = "/inner/defect/define/get", method = RequestMethod.GET)
    ResponseData getDetailById(@RequestParam Integer defectId);

    /**
     * 模糊查询不良定义Id
     *
     * @param defectName
     * @return
     */
    @RequestMapping(value = "/inner/defect/define/list/by/name", method = RequestMethod.GET)
    ResponseData listIdsByName(@RequestParam String defectName);


    /**
     * 新增质检不良项记录
     * @param defectRecordDTO
     * @return
     */
    @RequestMapping(value = "/inner/defect/addDefectRecords", method = RequestMethod.POST)
    ResponseData addDefectRecords(@RequestBody DefectRecordDTO defectRecordDTO);

}
