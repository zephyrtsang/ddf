package com.yelink.dfs.open.v1.production;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.entity.order.CustomerEntity;
import com.yelink.dfs.entity.order.CustomerMaterialListEntity;
import com.yelink.dfs.open.v1.production.dto.CustomerDeleteDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerDetailDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerInsertOrUpdateDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerMaterialInsertDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerMaterialListSelectDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerSelectDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerUpdateDTO;
import com.yelink.dfs.service.order.CustomerMaterialListService;
import com.yelink.dfs.service.order.CustomerService;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * 客户档案对外接口
 *
 * @author zhuang
 * @Date 2022/9/18 21:33
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/customers")
@Tag(name = "工作中心/V1/客户档案接口")
public class CustomerOpenController extends BaseController {

    private CustomerService customerService;
    private CustomerMaterialListService customerMaterialListService;

    /**
     * 查询客户列表
     *
     * @return
     */
    @Operation(summary = "查询客户列表",
            description = "查询条件可以包含以下条件\n" +
                    "当前页: current\n" +
                    "每页显示条数: size\n")
    @PostMapping("/list")
    public Result<PageResult<CustomerEntity>> list(@RequestBody CustomerSelectDTO selectDTO) {
        Page<CustomerEntity> list = customerService.list(selectDTO);
        return Result.success(list);
    }

    /**
     * 新增客户信息
     *
     * @param insertDto
     * @param bindingResult
     * @return
     */
    @Operation(summary = "新增客户信息", description = "返回状态码说明：\n" +
            "1233：客户名称不能重复\n" +
            "1232：客户代码不能重复：\n" + "1282：邮箱已存在")
    @PostMapping("/insert")
    @OpLog(module = "客户管理",
            opType = OperationType.ADD,
            objectType = "客户档案",
            detail = "新增了客户编号为#{customerCode}的客户",
            serviceClass = CustomerService.class,
            queryMethod = "detail",
            idField = "#customerEntity.customerId")
    public Result<Integer> add(@RequestBody @Validated CustomerInsertOrUpdateDTO insertDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        // 将对外接口的参数转换成系统中需要的参数
        CustomerEntity entity = JacksonUtil.convertObject(insertDto, CustomerEntity.class);
        customerService.addCustomer(entity);
        return Result.success(entity.getCustomerId());
    }

    /**
     * 新增-更新客户信息
     *
     * @param dto
     * @param bindingResult
     * @return
     */
    @Operation(summary = "新增-更新客户客户信息", description = "唯一标识:客户编码，不存在新增，存在则更新，返回状态码说明：\n" +
            "1233：客户名称不能重复\n" +
            "1232：客户代码不能重复\n" + "1282：邮箱已存在")
    @PostMapping("/upsert")
    @OpLog(module = "客户管理",
            opType = OperationType.ADD,
            objectType = "客户档案",
            detail = "新增了客户编号为#{customerCode}的客户",
            serviceClass = CustomerService.class,
            queryMethod = "detail",
            idField = "#customerEntity.customerId")
    public Result<Integer> upsert(@RequestBody @Validated CustomerInsertOrUpdateDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        // 将对外接口的参数转换成系统中需要的参数
        CustomerEntity entity = JacksonUtil.convertObject(dto, CustomerEntity.class);
        customerService.upsert(entity);
        return Result.success(entity.getCustomerId());
    }

    /**
     * 新增生效的客户信息
     *
     * @param bindingResult
     * @return
     */
    @Operation(summary = "新增生效的客户信息", description = "返回状态码说明：\n" +
            "1233：客户名称不能重复\n" +
            "1232：客户代码不能重复\n" +
            "1101：客户不存在\n" + "1282：邮箱已存在")
    @PostMapping("/insert/released")
    @OpLog(module = "客户管理",
            opType = OperationType.ADD,
            objectType = "客户档案",
            detail = "新增了客户编号为#{customerCode}的客户",
            serviceClass = CustomerService.class,
            queryMethod = "detail",
            idField = "#customerId")
    public Result<Integer> addReleasedCustomer(@RequestBody @Validated CustomerInsertOrUpdateDTO insertDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        // 将对外接口的参数转换成系统中需要的参数
        CustomerEntity entity = JacksonUtil.convertObject(insertDto, CustomerEntity.class);
        CustomerEntity customerEntity = customerService.addReleasedCustomer(entity);
        return Result.success(customerEntity.getCustomerId());
    }

    /**
     * 更新客户信息
     *
     * @param updateDTO
     * @param bindingResult
     * @return
     */
    @Operation(summary = "更新客户信息", description = "返回状态码说明：\n" +
            "1101：客户不存在\n" + "1282：邮箱已存在" + "1282：邮箱已存在")
    @PutMapping("/update")
    @OpLog(module = "客户管理",
            opType = OperationType.UPDATE,
            objectType = "客户档案",
            detail = "修改了客户编号为#{customerCode}的客户",
            serviceClass = CustomerService.class,
            queryMethod = "detail",
            idField = "#updateDTO.customerId")
    public Result update(@RequestBody @Validated CustomerUpdateDTO updateDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        // 将对外接口的参数转换成系统中需要的参数
        CustomerEntity entity = JacksonUtil.convertObject(updateDTO, CustomerEntity.class);
        customerService.updateCustomer(entity);
        return Result.success();
    }

    /**
     * 通过Id删除客户信息
     *
     * @param id 客户ID
     * @return
     */
    @Parameter(name = "id", required = true, description = "客户ID")
    @Operation(summary = "通过Id删除客户信息")
    @DeleteMapping("/delete/{id}")
    @OpLog(module = "客户管理",
            opType = OperationType.DELETE,
            objectType = "客户档案",
            detail = "删除了客户编号为#{customerCode}的客户",
            serviceClass = CustomerService.class,
            queryMethod = "detail",
            idField = "#id")
    public Result delete(@PathVariable Integer id) {
        customerService.deleteCustomerById(id);
        return Result.success();
    }

    /**
     * 通过名称或编码删除客户信息
     *
     * @param dto
     * @return
     */
    @Operation(summary = "通过名称或编码删除客户信息")
    @DeleteMapping("/delete")
    public Result delete(@RequestBody CustomerDeleteDTO dto) {
        CustomerEntity customerEntity;
        if (StringUtils.isNotBlank(dto.getCustomerCode())) {
            customerEntity = customerService.lambdaQuery().eq(CustomerEntity::getCustomerCode, dto.getCustomerCode()).one();
        } else if (StringUtils.isNotBlank(dto.getCustomerName())) {
            customerEntity = customerService.lambdaQuery().eq(CustomerEntity::getCustomerName, dto.getCustomerName()).one();
        } else {
            return Result.fail();
        }
        if (customerEntity == null) {
            return Result.success();
        }
        customerService.deleteCustomerById(customerEntity.getCustomerId());
        return Result.success();
    }

    /**
     * 通过Id查询客户信息
     *
     * @param id 客户ID
     * @return
     */
    @Parameter(name = "id", required = true, description = "客户ID")
    @Operation(summary = "通过Id查询客户信息")
    @GetMapping("/detail/{id}")
    public Result<CustomerEntity> detailById(@PathVariable Integer id) {
        CustomerEntity customerEntity = customerService.detail(id);
        return Result.success(customerEntity);
    }

    /**
     * 通过客户编码查询客户信息
     *
     * @param dto 客户编码
     * @return
     */
    @Operation(summary = "通过客户编码查询客户信息")
    @PostMapping("/detail/code")
    public Result<CustomerEntity> detailByCode(@RequestBody CustomerDetailDTO dto) {
        CustomerEntity entity = customerService.lambdaQuery().eq(StringUtils.isNotBlank(dto.getCustomerCode()), CustomerEntity::getCustomerCode, dto.getCustomerCode())
                .eq(StringUtils.isNotBlank(dto.getCustomerName()), CustomerEntity::getCustomerName, dto.getCustomerName())
                .eq(!Objects.isNull(dto.getCusState()), CustomerEntity::getCusState, dto.getCusState()).one();
        CustomerEntity detail = null;
        if (Objects.nonNull(entity)) {
            detail = customerService.detail(entity.getCustomerId());
        }
        return Result.success(detail);
    }


    /**
     * 查询客户物料清单列表
     *
     * @return
     */
    @PostMapping("/materials/list")
    @Operation(summary = "查询客户物料清单列表")
    public Result<PageResult<CustomerMaterialListEntity>> getMaterialList(@RequestBody CustomerMaterialListSelectDTO selectDTO) {
        return Result.success(customerMaterialListService.list(selectDTO));
    }

    /**
     * 全量刷新客户物料清单
     * 以客户维度，全量覆盖物料信息
     *
     * @param
     * @return
     */
    @PostMapping("/materials/insert")
    @Operation(summary = "全量刷新客户物料清单", description = "以客户维度，全量覆盖物料信息，会将以前数据删除")
    // @OperLog(module = "销售管理", type = OperationType.UPDATE, desc = "刷新了客户编码为#{customerCode}的客户物料清单")
    @OpLog(module = "客户管理",
            opType = OperationType.UPDATE,
            objectType = "客户物料清单",
            detail = "刷新了客户编码为#{customerCode}的客户物料清单")
    public ResponseData refreshCustomerMaterialsByCustomer(@RequestBody CustomerMaterialInsertDTO insertDTO) {
        insertDTO.setCreateBy(getUsername());
        CustomerEntity customerEntity = JacksonUtil.convertObject(insertDTO, CustomerEntity.class);
        customerService.saveCustomerMaterials(customerEntity);
        return success(insertDTO);
    }

    /**
     * 增量新增客户物料清单
     * 以客户维度，不覆盖所有的物料信息，仅增量新增物料信息
     *
     * @param
     * @return
     */
    @PostMapping("/materials/increment")
    @Operation(summary = "增量新增客户物料清单", description = "以客户维度，不覆盖所有的物料信息，仅增量新增物料信息")
    // @OperLog(module = "销售管理", type = OperationType.UPDATE, desc = "刷新了客户编码为#{customerCode}的客户物料清单")
    @OpLog(module = "客户管理",
            opType = OperationType.UPDATE,
            objectType = "客户物料清单",
            detail = "刷新了客户编码为#{customerCode}的客户物料清单")
    public ResponseData incrementCustomerMaterialsByCustomer(@RequestBody CustomerMaterialInsertDTO insertDTO) {
        insertDTO.setCreateBy(getUsername());
        customerService.incrementCustomerMaterialsByCustomer(insertDTO);
        return success(insertDTO);
    }

    /**
     * 更新已存在的客户物料清单
     *
     * @param
     * @return
     */
    @PostMapping("/materials/update")
    @Operation(summary = "更新已存在的客户物料清单", description = "更新的已有客户物料信息，仅更新已存在的客户物料")
    // @OperLog(module = "销售管理", type = OperationType.UPDATE, desc = "更新了客户编码为#{customerCode}的客户物料清单")
    @OpLog(module = "客户管理",
            opType = OperationType.UPDATE,
            objectType = "客户物料清单",
            detail = "刷新了客户编码为#{customerCode}的客户物料清单")
    public ResponseData updateCustomerMaterialsByCustomer(@RequestBody CustomerMaterialInsertDTO insertDTO) {
        insertDTO.setCreateBy(getUsername());
        customerService.updateCustomerMaterialsByCustomer(insertDTO);
        return success(insertDTO);
    }

    /**
     * 删除客户物料清单
     *
     * @param
     * @return
     */
    @DeleteMapping("/materials/delete")
    @Operation(summary = "删除客户物料清单")
    @Parameters({
            @Parameter(name = "customerCode", required = true, description = "客户编号"),
            @Parameter(name = "materialCode", required = true, description = "物料编码"),
    })
    // @OperLog(module = "销售管理", type = OperationType.DELETE, desc = "删除了客户编号为#{customerCode}的客户，物料编码为#{materialCode}的物料")
    @OpLog(module = "客户管理",
            opType = OperationType.DELETE,
            detail = "删除了客户编号为#{customerCode}的客户，物料编码为#{materialCode}的物料")
    public ResponseData deleteRawMaterial(@RequestParam(value = "customerCode") String customerCode,
                                          @RequestParam(value = "materialCode") String materialCode) {
        CustomerMaterialListEntity entity = customerMaterialListService.removeEntityById(materialCode, customerCode);
        return success(entity);
    }


    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            customer.add：新增客户
            customer.update：修改客户
            customer.delete：删除客户
            customerMaterial.add：全量覆盖客户物料
            customerMaterial.increment：增量新增客户物料
            customerMaterial.update：更新已存在的客户物料清单
            customerMaterial.delete：删除客户物料""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增客户", description = "customer.add"),
                    @Parameter(name = "修改客户", description = "customer.update"),
                    @Parameter(name = "删除客户", description = "customer.delete"),
                    @Parameter(name = "全量覆盖客户物料", description = "customerMaterial.add"),
                    @Parameter(name = "增量新增客户物料", description = "customerMaterial.increment"),
                    @Parameter(name = "更新已存在的客户物料清单", description = "customerMaterial.update"),
                    @Parameter(name = "删除客户物料", description = "customerMaterial.delete"),
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<CustomerEntity>> message() {
        return KafkaMessageResult.success();
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            customer.statusChange：客户状态变更
            """,
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data_state"),
                    @Parameter(name = "客户状态变更", description = "customer.statusChange")
            })
    @GetMapping("/kafka/message/state")
    public KafkaMessageResult<NewMessageEntity<CustomerEntity>> stateMessage() {
        return KafkaMessageResult.success();
    }


}
