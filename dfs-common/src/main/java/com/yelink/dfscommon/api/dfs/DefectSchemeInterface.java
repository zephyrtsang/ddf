package com.yelink.dfscommon.api.dfs;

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
public interface DefectSchemeInterface {

    /**
     * 通过工艺工序id集 获取质检方案集合
     *
     * @param craftProcedureIds 工艺工序id集
     * @return 质检方案集合
     */
    @RequestMapping(value = "/inner/defect-scheme/list/craft-procedure-ids", method = RequestMethod.POST)
    ResponseData listByCraftProcedureIds(@RequestBody List<Integer> craftProcedureIds);

    /**
     * 质检方案明细
     * @param schemeId 方案id
     * @return 明细
     */
    @RequestMapping(value = "/inner/defect-scheme/detail", method = RequestMethod.GET)
    ResponseData defectSchemeDetail(@RequestParam Integer schemeId);

}
