package com.yelink.dfs.open.v1.common;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.common.dto.TermsInsertDTO;
import com.yelink.dfs.open.v1.common.dto.TermsSelectDTO;
import com.yelink.dfs.open.v1.common.dto.TermsUpdateDTO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description: 条款管理对外接口
 * @Author: zhuangwq
 * @Date: 2022/9/19
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/terms")
@Tag(name = "配置中心/V1/条款管理接口")
public class TermsOpenController extends BaseController {

    private DictService dictService;

    /**
     * 查询条款列表
     *
     * @return
     */
    @Operation(summary = "条款列表")
    @PostMapping("/list")
    public Result<PageResult<DictEntity>> termsList(@RequestBody TermsSelectDTO selectDTO) {
        Page<DictEntity> list = dictService.termsList(selectDTO);
        return Result.success(list);
    }

    /**
     * 新增条款信息
     *
     * @param insertDTO
     * @return
     */
    @Operation(summary = "新增条款信息", description = "返回状态码说明：\n" +
            "4501：条款名称重复")
    @PostMapping("/insert")
    public Result<Integer> addTerms(@RequestBody @Validated({DictEntity.TermsInsert.class}) TermsInsertDTO insertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        // 将对外接口的参数转换成系统中需要的参数
        DictEntity entity = JSON.parseObject(JSON.toJSONString(insertDTO), DictEntity.class);
        dictService.addTerms(entity);
        return Result.success(entity.getId());
    }

    /**
     * 更新条款信息
     *
     * @param updateDTO
     * @param bindingResult
     * @return
     */
    @Operation(summary = "更新条款信息")
    @PutMapping("/update")
    public Result updateTerms(@RequestBody @Validated({DictEntity.TermsUpdate.class}) TermsUpdateDTO updateDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        // 将对外接口的参数转换成系统中需要的参数
        DictEntity entity = JSON.parseObject(JSON.toJSONString(updateDTO), DictEntity.class);
        dictService.updateTerms(entity);
        return Result.success();
    }

    /**
     * 删除条款信息
     *
     * @param id
     * @return
     */
    @Parameter(name = "id", description = "条款ID")
    @Operation(summary = "删除条款信息")
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        dictService.deleteTerms(id);
        return Result.success();
    }


    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            term.add：新增条款
            term.delete：删除条款
            term.update：修改条款""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增条款", description = "term.add"),
                    @Parameter(name = "删除条款", description = "term.update"),
                    @Parameter(name = "修改条款", description = "term.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<DictEntity>> message() {
        return KafkaMessageResult.success();
    }

}
