package com.yelink.dfs.controller.target;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.target.CombineTargetRuleEnum;
import com.yelink.dfs.entity.target.CombineTargetEntity;
import com.yelink.dfs.entity.target.CombineTargetRecordEntity;
import com.yelink.dfs.service.target.CombineTargetRecordService;
import com.yelink.dfs.service.target.CombineTargetService;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.oplog.constant.OperationType;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;


/**
 * @author Chensn
 * 组合指标
 * @Date 2022/5/11 14:20
 */
@RestController
@RequestMapping("/combine")
@AllArgsConstructor
@Slf4j
public class CombineTargetController extends BaseController {
    private CombineTargetRecordService combineTargetRecordService;
    private CombineTargetService combineTargetService;


    /**
     * 获取组合指标列表
     *
     * @param modelId
     * @return
     */
    @GetMapping("/list")
    public ResponseData getList(@RequestParam(value = "modelId") Integer modelId) {
        List<CombineTargetEntity> list = combineTargetService.getList(modelId);
        return success(list);
    }

    /**
     * 获取组合指标详情
     */
    @GetMapping("/detail")
    public ResponseData getDetail(@RequestParam(value = "id") Integer id) {
        CombineTargetEntity combineTargetEntity = combineTargetService.getById(id);
        if (combineTargetEntity != null) {
            combineTargetEntity.setStrategyName(CombineTargetRuleEnum.getNameByCode(combineTargetEntity.getStrategy()));
            return success(combineTargetEntity);
        }
        return null;
    }

    /**
     * 组合指标编辑
     */
    @PutMapping("/edit")
    @OpLog(module = "组合指标",
            opType = OperationType.UPDATE,
            objectId = "#{combineTargetName}",
            objectType = "组合指标",
            detail = "修改了组合指标中文名为#{combineTargetName}",
            serviceClass = CombineTargetService.class,
            idField = "#edit.id"
    )
    public ResponseData edit(@RequestBody CombineTargetEntity entity) {
        String username = getUsername();
        CombineTargetEntity edit = combineTargetService.edit(entity, username);
        return success(edit);
    }

    /**
     * 组合指标删除
     *
     * @param id 组合指标id
     * @return
     */
    @DeleteMapping("/delete")
    @OpLog(module = "组合指标",
            opType = OperationType.DELETE,
            objectId = "#{combineTargetName}",
            objectType = "组合指标",
            detail = "删除了组合指标中文名为#{combineTargetName}",
            serviceClass = CombineTargetService.class,
            idField = "#id"
    )
    public ResponseData delete(@RequestParam(value = "id") Integer id) {
        return success(combineTargetService.removeById(id));
    }

    /**
     * 查询组合指标的历史记录
     *
     * @param entity
     * @return
     */
    @PostMapping("/history")
    public ResponseData getCombineHistory(@RequestBody CombineTargetRecordEntity entity) {
        Page<CombineTargetRecordEntity> page = combineTargetRecordService.getCombineHistory(entity);
        return success(page);
    }

    /**
     * 获取组合指标规则枚举列表
     *
     * @return
     */
    @GetMapping("/enum/list")
    public ResponseData getEnumList() {
        List<CommonType> list = new ArrayList<>();
        CombineTargetRuleEnum[] values = CombineTargetRuleEnum.values();
        for (CombineTargetRuleEnum value : values) {
            CommonType type = new CommonType();
            type.setCode(value.getCode());
            type.setName(value.getType());
            list.add(type);
        }
        return success(list);
    }
}
