package com.yelink.dfs.open.v1.common;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.model.CompanyEntity;
import com.yelink.dfs.open.v1.common.dto.CompanyInsertDTO;
import com.yelink.dfs.open.v1.common.dto.CompanyUpdateDTO;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.model.CompanyService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * @description: 公司信息
 * @author: shuang
 * @time: 2021/12/24
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/companies")
@Tag(name = "工作中心/V1/公司信息接口")
public class CompanyOpenController extends BaseController {

    private CompanyService companyService;
    private WorkPropertise workPropertise;

    /**
     * 查询当前公司信息
     *
     * @return
     */
    @Operation(summary = "查询当前公司信息")
    @GetMapping
    public Result<CompanyEntity> detail() {
        return Result.success(companyService.detail());
    }

    /**
     * 保存公司信息
     *
     * @param dto
     * @return
     */
    @Operation(summary = "保存公司信息")
    @PostMapping("add")
    public Result add(@RequestBody @Valid CompanyInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        CompanyEntity entity = JacksonUtil.convertObject(dto, CompanyEntity.class);
        entity.setCreateTime(new Date());
        entity.setUpdateTime(new Date());
        companyService.updateEntity(entity);
        return Result.success(entity.getCid());
    }

    /**
     * 更新公司信息
     *
     * @param dto
     * @return
     */
    @Operation(summary = "更新公司信息")
    @PutMapping("update")
    public Result update(@RequestBody @Valid CompanyUpdateDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        CompanyEntity entity = JacksonUtil.convertObject(dto, CompanyEntity.class);
        entity.setUpdateTime(new Date());
        companyService.updateEntity(entity);
        return Result.success();
    }

    /**
     * 查询所属工厂
     *
     * @param
     * @return
     */
    @Operation(summary = "查询所属工厂")
    @GetMapping("/factory")
    public Result<String> getFactory() {
        return Result.success(workPropertise.getFactory());
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            company.update：更新公司信息""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "更新公司信息", description = "company.update"),
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<CompanyEntity>> message() {
        return KafkaMessageResult.success();
    }

}
