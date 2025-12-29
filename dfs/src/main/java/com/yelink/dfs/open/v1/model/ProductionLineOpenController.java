package com.yelink.dfs.open.v1.model;

import com.yelink.dfs.common.BaseController;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.open.v1.model.dto.ProductionLineDetailDTO;
import com.yelink.dfs.open.v1.model.dto.ProductionLineInsertDTO;
import com.yelink.dfs.open.v1.model.dto.ProductionLinePageDTO;
import com.yelink.dfs.open.v1.model.dto.ProductionLineUpdateDTO;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.sys.AppFacService;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.Objects;


/**
 * @Description: 生产线接口
 * @Author: zhuangweiqin
 * @Date: 2020/12/3
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/lines")
@Tag(name = "工作中心/V1/制造单元接口")
public class ProductionLineOpenController extends BaseController {

    private ProductionLineService productionLineService;
    private AppFacService appFacService;
    /**
     * 添加产线
     *
     * @param dto 产线实体
     * @return
     */
    @Operation(summary = "添加产线", description = "返回状态码说明：\n" +
            "5111：所填写产线编号已存在\n" +
            "5112：所填写产线名称已存在")
    @PostMapping("/insert")
    // @OperLog(module = "工厂配置", type = OperationType.ADD, desc = "新增了产线编码为#{productionLineCode}的产线")
    @OpLog(module = "工厂配置",
            opType = OperationType.ADD,
            objectType = "制造单元",
            detail = "新增了产线编码为#{productionLineCode}的制造单元",
            serviceClass = ProductionLineService.class
    )
    public Result add(@RequestBody @Valid ProductionLineInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        ProductionLineEntity entity = JacksonUtil.convertObject(dto, ProductionLineEntity.class);
        entity.setCreateDate(new Date());
        entity.setUpdateDate(new Date());
        productionLineService.addEntity(entity, entity.getCreateBy());
        return Result.success(entity.getProductionLineId());
    }

    /**
     * 更新产线
     *
     * @param dto 产线实体
     * @return
     */
    @Operation(summary = "更新产线", description = "返回状态码说明：\n" +
            "5139：制造单元已关联工单，无法更换工作中心\n" +
            "1208：操作此条数据失败")
    @PutMapping("/update")
    // @OperLog(module = "工厂配置", type = OperationType.UPDATE, desc = "更新了产线编码为#{productionLineCode}的产线")
    @OpLog(module = "工厂配置",
            opType = OperationType.UPDATE,
            objectType = "制造单元",
            detail = "修改了产线编码为#{productionLineCode}的产线",
            serviceClass = ProductionLineService.class,
            queryMethod = "detail",
            idField = "#dto.productionLineId"
    )
    public Result update(@RequestBody @Valid ProductionLineUpdateDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        ProductionLineEntity entity = JacksonUtil.convertObject(dto, ProductionLineEntity.class);
        entity.setUpdateDate(new Date());
        productionLineService.updateEntity(entity);
        return Result.success();
    }

    /**
     * 删除产线
     *
     * @param id 产线id
     * @return
     */
    @Operation(summary = "删除产线", description = "返回状态码说明：\n" +
            "6124：该产线已绑定工单，不允许删除\n" +
            "6000：产线已绑定工位")
    @Parameter(name = "id", description = "产线id")
    @DeleteMapping("/delete/{id}")
    // @OperLog(module = "工厂配置", type = OperationType.DELETE, desc = "删除了产线编码为#{productionLineCode},产线名称为#{name}的产线")
    @OpLog(module = "工厂配置",
            opType = OperationType.DELETE,
            objectType = "制造单元",
            detail = "删除了产线编码为#{productionLineCode},产线名称为#{name}的产线",
            serviceClass = ProductionLineService.class,
            idField = "#id"
    )
    public Result delete(@PathVariable Integer id) {
        productionLineService.deleteLine(id);
        return Result.success();
    }

    /**
     * 查询产线列表
     *
     * @param
     * @return
     */
    @GetMapping("/list")
    @Operation(summary = "查询产线列表", hidden = true)
    public Result<PageResult<ProductionLineEntity>> listToWebAll(@RequestBody ProductionLinePageDTO dto) {
        return Result.success(productionLineService.list(dto));
    }

    /**
     * 查询产线列表
     * post请求
     * 保留get，保持兼容
     *
     * @param
     * @return
     */
    @Operation(summary = "查询产线列表")
    @PostMapping("/list")
    public Result<PageResult<ProductionLineEntity>> listToWeb(@RequestBody ProductionLinePageDTO dto) {
        return Result.success(productionLineService.list(dto));
    }

    /**
     * 查询产线详情
     *
     * @param id 产线id
     * @return
     */
    @Operation(summary = "查询产线详情")
    @Parameter(name = "id", description = "产线id")
    @GetMapping("/detail/{id}")
    public Result<ProductionLineEntity> detail(@PathVariable("id") Integer id) {
        ProductionLineEntity entity = productionLineService.detail(id);
        return Result.success(entity);
    }

    /**
     * 查询产线详情
     *
     * @param detailDTO 产线编码
     * @return
     */
    @Operation(summary = "查询产线详情")
    @PostMapping("/detail")
    public Result<ProductionLineEntity> detail(@RequestBody ProductionLineDetailDTO detailDTO) {
        ProductionLineEntity one = productionLineService.lambdaQuery().eq(ProductionLineEntity::getProductionLineCode, detailDTO.getFullCode()).one();
        if (Objects.isNull(one)) {
            return Result.success();
        }
        ProductionLineEntity entity = productionLineService.detail(one.getProductionLineId());
        return Result.success(entity);
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            productionLine.add：新增制造单元
            productionLine.update：更新制造单元
            productionLine.delete：删除制造单元""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增制造单元", description = "productionLine.add"),
                    @Parameter(name = "更新制造单元", description = "productionLine.update"),
                    @Parameter(name = "删除制造单元", description = "productionLine.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<ProductionLineEntity>> message() {
        return KafkaMessageResult.success();
    }

    /**
     * 查询所有产线
     * @param
     * @return
     */
    @Operation(summary = "查询产线列表")
    @GetMapping("/list/all")
    public Result<List<ProductionLineEntity>> listAll() {
        return Result.success(productionLineService.list());
    }

}
