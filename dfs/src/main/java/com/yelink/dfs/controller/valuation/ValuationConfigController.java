package com.yelink.dfs.controller.valuation;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.valuation.ValuationCalMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigStateEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigTypeEnum;
import com.yelink.dfs.entity.valuation.ValuationConfigEntity;
import com.yelink.dfs.entity.valuation.dto.ValuationConfigInsertDTO;
import com.yelink.dfs.entity.valuation.dto.ValuationConfigSelectDTO;
import com.yelink.dfs.entity.valuation.dto.ValuationConfigUpdateDTO;
import com.yelink.dfs.entity.valuation.vo.ValuationConfigVO;
import com.yelink.dfs.entity.valuation.vo.ValuationExcelVO;
import com.yelink.dfs.service.impl.valuation.ValuationConfigImportService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.valuation.ValuationConfigService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.entity.common.BatchChangeStateDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelTemplateImportUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.oplog.constant.OperationType;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @author idea
 */
@Slf4j
@RestController
@RequestMapping("/valuation/config")
public class ValuationConfigController extends BaseController {

    @Resource
    private ValuationConfigService valuationConfigService;
    @Resource
    private ValuationConfigImportService valuationConfigImportService;

    @GetMapping("/method/list")
    public ResponseData methodList() {
        return ResponseData.success(CommonType.covertToList(ValuationConfigMethodEnum.class));
    }

    @GetMapping("/cal_method/list")
    public ResponseData calMethodList() {
        return ResponseData.success(CommonType.covertToList(ValuationCalMethodEnum.class));
    }

    @GetMapping("/type/list")
    public ResponseData typeList() {
        return ResponseData.success(CommonType.covertToList(ValuationConfigTypeEnum.class));
    }

    @GetMapping("/state/list")
    public ResponseData stateList() {
        return ResponseData.success(CommonType.covertToList(ValuationConfigStateEnum.class));
    }

    @PostMapping("/add")
    @OpLog(module = "工资配置",
            opType = OperationType.ADD,
            objectType = "工资配置",
            detail = "新增了工资配置",
            serviceClass = ValuationConfigService.class,
            queryMethod = "detail",
            idField = "#entity.id"
    )
    public ResponseData add(@RequestBody @Validated ValuationConfigInsertDTO dto){
        ValuationConfigEntity entity = valuationConfigService.add(dto);
        return ResponseData.success(entity);
    }

    @PostMapping("/update")
    @OpLog(module = "工资配置",
            opType = OperationType.UPDATE,
            objectType = "工资配置",
            detail = "更新了工资配置",
            serviceClass = ValuationConfigService.class,
            queryMethod = "detail",
            idField = "#entity.id"
    )
    public ResponseData update(@RequestBody @Validated ValuationConfigUpdateDTO dto){
        valuationConfigService.update(dto);
        return ResponseData.success();
    }

    @PostMapping("/checkExistNoAudit")
    public ResponseData checkExistNoAudit(@RequestBody @Validated ValuationConfigUpdateDTO dto){
        return ResponseData.success(valuationConfigService.checkExistNoAudit(dto));
    }

    @GetMapping("/delete")
    @OpLog(module = "工资配置",
            opType = OperationType.DELETE,
            objectType = "工资配置",
            detail = "删除了工资配置",
            serviceClass = ValuationConfigService.class,
            queryMethod = "detail",
            idField = "#id"
    )
    public ResponseData delete(@RequestParam("id") Integer id){
        valuationConfigService.delete(id);
        return ResponseData.success();
    }

    @GetMapping("/detail")
    public ResponseData detail(@RequestParam("id") Integer id){
        ValuationConfigVO vo = valuationConfigService.detail(id);
        return ResponseData.success(vo);
    }

    @GetMapping("/page")
    public ResponseData page(ValuationConfigSelectDTO dto){
        Page<ValuationConfigVO> page = valuationConfigService.getPage(dto);
        return ResponseData.success(page);
    }

    @GetMapping("/download-template")
    public void download(HttpServletResponse response) throws IOException {
        byte[] bytes = ExcelUtil.exportDefaultExcel("classpath:template/valuationConfigTemplate.xlsx");
        ExcelTemplateImportUtil.responseToClient(response, bytes, "工资配置模板" + Constant.XLSX);
    }

    @PostMapping("/import")
    public ResponseData importData(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        if (!ExcelUtil.isExcelFile(originalFilename)) {
            throw new ResponseException(RespCodeEnum.PARSING_DATA_IS_EMPTY);
        }
        valuationConfigImportService.importExcel(originalFilename, file.getInputStream());
        return ResponseData.success();
    }

    @GetMapping("/importProgress")
    public ResponseData importProgress() {
        return ResponseData.success(valuationConfigImportService.importProgress());
    }

    @GetMapping("/export")
    public void export(ValuationConfigSelectDTO dto, HttpServletResponse response) throws IOException {
        dto.setCurrent(null);
        dto.setSize(null);
        Page<ValuationConfigVO> page = valuationConfigService.getPage(dto);
        List<ValuationExcelVO> exportList = JSON.parseArray(JSON.toJSONString(page.getRecords()), ValuationExcelVO.class);
        EasyExcelUtil.export(response, "valuationConfigFile", "valuationConfigSheet", exportList, ValuationExcelVO.class);
    }

    /**
     * 批量编辑
     */
    @PostMapping("/batch/update")
    public ResponseData batchUpdate(@RequestBody BatchChangeStateDTO batchApprovalDTO) {
        if (CollectionUtils.isEmpty(batchApprovalDTO.getIds())) {
            return ResponseData.fail("编辑的单据id为空");
        }
        String username = getUsername();
        Boolean ret = valuationConfigService.batchUpdate(batchApprovalDTO, username);
        return ResponseData.success(ret);
    }

    /**
     * 批量删除
     */
    @PostMapping("/batch/delete")
    public ResponseData batchDelete(@RequestBody List<Integer> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return ResponseData.fail("编辑的单据id为空");
        }
        valuationConfigService.batchDelete(ids);
        return ResponseData.success();
    }

}
