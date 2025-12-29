package com.yelink.dfs.open.v1.approve;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.approve.config.ApproveConfigAddDTO;
import com.yelink.dfs.entity.approve.config.ApproveConfigEntity;
import com.yelink.dfs.entity.approve.config.ApproveNodeConfigEntity;
import com.yelink.dfs.entity.approve.config.ApproveNodeFieldEntity;
import com.yelink.dfs.entity.approve.config.ApproveNodeModuleEntity;
import com.yelink.dfs.entity.approve.config.ApproveRecordEntity;
import com.yelink.dfs.entity.approve.config.dto.ApproveFullPathCodeDTO;
import com.yelink.dfs.open.v1.approve.dto.ApproveFullPathCodeSelectDTO;
import com.yelink.dfs.open.v1.approve.dto.ApproveNodeConfigInsertDTO;
import com.yelink.dfs.open.v1.approve.dto.ApproveNodeConfigUpdateDTO;
import com.yelink.dfs.open.v1.approve.dto.ApproveNodeFieldInsertDTO;
import com.yelink.dfs.open.v1.approve.dto.ApproveNodeFieldUpdateDTO;
import com.yelink.dfs.open.v1.approve.dto.ApproveNodeModuleInsertDTO;
import com.yelink.dfs.open.v1.approve.dto.ApproveNodeModuleUpdateDTO;
import com.yelink.dfs.open.v1.approve.dto.SubmitApproveDTO;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.approve.config.ApproveNodeConfigService;
import com.yelink.dfs.service.approve.config.ApproveNodeFieldService;
import com.yelink.dfs.service.approve.config.ApproveNodeModuleService;
import com.yelink.dfs.service.approve.config.ApproveTemplateService;
import com.yelink.dfscommon.constant.approve.config.IsApproveEnum;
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
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author yejiarun
 * @description 模块审批管理
 * @Date 2021/05/24
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/approve")
@Tag(name = "配置中心/V1/模块审批管理")
public class ApproveConfigOpenController extends BaseController {

    private ApproveConfigService approveConfigService;
    private ApproveNodeConfigService approveNodeConfigService;
    private ApproveNodeFieldService approveNodeFieldService;
    private ApproveNodeModuleService approveNodeModuleService;
    private ApproveTemplateService approveTemplateService;

    /**
     * 查询所有审批配置
     *
     * @return
     */
    @Operation(summary = "查询所有审批配置(废弃)", description = "查询所有审批配置(废弃)，3.17版本后废弃", hidden = true)
    @GetMapping("/list")
    public Result<List<ApproveConfigEntity>> getList() {
        List<ApproveConfigEntity> list = approveConfigService.getList();
        return Result.success(list);
    }

    /**
     * 更新所有配置
     *
     * @return
     */
    @Operation(summary = "更新所有配置(废弃)", description = "更新所有配置(废弃)，3.17版本后废弃", hidden = true)
    @PostMapping("/update/list")
    public Result updateBatchById(@RequestBody List<ApproveConfigEntity> list) {
        approveConfigService.saveOrUpdateBatchById(list);
        return Result.success();
    }

    /**
     * 判断模块是否开启审批功能（旧）
     *
     * @param approveModuleCode 需要审批的模块枚举code
     * @return
     */
    @Operation(summary = "判断模块是否开启审批功能（旧）", hidden = true)
    @GetMapping("/enable/approve")
    public Result isEnableApproveConfigByCode(@RequestParam String approveModuleCode) {
        Boolean enable = approveConfigService.getConfigByCode(approveModuleCode);
        return Result.success(enable);
    }

    /**
     * 判断节点是否开启审批功能
     *
     * @param dto
     * @return
     */
    @Operation(summary = "判断节点是否开启审批功能", description = "判断节点是否开启审批功能，0：关闭，1：系统审批，2：企微审批")
    @PostMapping("/get/approve/config")
    public Result isEnableApproveConfigByCode2(@RequestBody ApproveFullPathCodeSelectDTO dto) {
        Integer approveConfig = approveNodeConfigService.getApproveConfig(dto.getFullPathCode());
        return Result.success(approveConfig);
    }

    @Operation(summary = "添加审批项(废弃)", description = "添加审批项(废弃)，3.17版本后废弃", hidden = true)
    @GetMapping("/add")
    public Result<?> addApproveConfig(@RequestParam ApproveConfigAddDTO dto) {
        approveConfigService.addApproveConfig(dto);
        return Result.success();
    }

    @Operation(summary = "添加审批项post(废弃)", description = "添加审批项post(废弃)，3.17版本后废弃", hidden = true)
    @PostMapping("/add2")
    public Result<?> addApproveConfig2(@RequestBody ApproveConfigAddDTO dto) {
        approveConfigService.addApproveConfig(dto);
        return Result.success();
    }

    @Operation(summary = "删除审批项(废弃)", description = "删除审批项(废弃)，3.17版本后废弃", hidden = true)
    @GetMapping("/delete")
    public Result<?> deleteApproveConfig(Integer id) {
        approveConfigService.deleteApproveConfig(id);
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
            approve.update：修改审批""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "修改审批", description = "approve.update"),
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<ApproveConfigEntity>> message() {
        return KafkaMessageResult.success();
    }

    /**
     * 新增审批节点
     *
     * @param
     * @return
     */
    @Operation(summary = "新增审批节点", description = "新增审批节点")
    @PostMapping("/node/add")
    public Result addNode(@RequestBody List<ApproveNodeConfigInsertDTO> dtos) {
        List<ApproveNodeConfigEntity> list = JacksonUtil.convertArray(dtos, ApproveNodeConfigEntity.class);
        approveNodeConfigService.saveBatch(list);
        return Result.success();
    }

    /**
     * 更新审批节点
     *
     * @param
     * @return
     */
    @Operation(summary = "更新审批节点", description = "更新审批节点")
    @PostMapping("/node/update")
    public Result updateNode(@RequestBody List<ApproveNodeConfigUpdateDTO> dtos) {
        List<ApproveNodeConfigEntity> list = JacksonUtil.convertArray(dtos, ApproveNodeConfigEntity.class);
        approveNodeConfigService.updateBatchById(list);
        return Result.success();
    }

    /**
     * 新增审批模块
     *
     * @param
     * @return
     */
    @Operation(summary = "新增审批模块", description = "新增审批模块")
    @PostMapping("/node/module/add")
    public Result addNodeModule(@RequestBody List<ApproveNodeModuleInsertDTO> dtos) {
        List<ApproveNodeModuleEntity> list = JacksonUtil.convertArray(dtos, ApproveNodeModuleEntity.class);
        approveNodeModuleService.saveBatch(list);
        return Result.success();
    }

    /**
     * 更新审批模板
     *
     * @param
     * @return
     */
    @Operation(summary = "更新审批模板", description = "更新审批模板")
    @PostMapping("/node/module/update")
    public Result updateNodeModule(@RequestBody List<ApproveNodeModuleUpdateDTO> dtos) {
        List<ApproveNodeModuleEntity> list = JacksonUtil.convertArray(dtos, ApproveNodeModuleEntity.class);
        approveNodeModuleService.updateBatchById(list);
        return Result.success();
    }

    /**
     * 新增审批节点字段
     *
     * @param
     * @return
     */
    @Operation(summary = "新增审批节点字段", description = "新增审批节点字段")
    @PostMapping("/node/field/add")
    public Result addNodeField(@RequestBody List<ApproveNodeFieldInsertDTO> dtos) {
        List<ApproveNodeFieldEntity> list = JacksonUtil.convertArray(dtos, ApproveNodeFieldEntity.class);
        approveNodeFieldService.saveBatch(list);
        return Result.success();
    }

    /**
     * 更新审批节点字段
     *
     * @param
     * @return
     */
    @Operation(summary = "更新审批节点字段", description = "更新审批节点字段")
    @PostMapping("/node/field/update")
    public Result updateNodeField(@RequestBody List<ApproveNodeFieldUpdateDTO> dtos) {
        List<ApproveNodeFieldEntity> list = JacksonUtil.convertArray(dtos, ApproveNodeFieldEntity.class);
        approveNodeFieldService.updateBatchById(list);
        return Result.success();
    }

    /**
     * 提交企微审批
     *
     * @return
     */
    @Operation(summary = "提交企微审批", description = """
            附件说明：每个附件大小必须大于5字节，小于20MB，一个审批单最多6个附件
            工单提交生效审批示例：
            ```js
            {
                // 工单生效审批配置的全路径编码
                "fullPathCode": "workOrder.releasedApprove",
                // 工单号
                "orderNumber": "GD20251111001",
                // 工单对象(即WorkOrderEntity)
                "orderObject": {
                    // 工单号
                    "workOrderNumber": "GD20251111001",
                    // 物料编码
                    "materialCode": "WL20251105002",
                    // 附件列表
                    "appendixEntities": [
                        {
                            // 附件名称
                            "fileName": "图片.png",
                            // 附件地址
                            "filePath": "group1/dfs/20251103100207657.png"
                        }
                    ]
                    // 更多工单信息
                    ...
                },
                // 用户名
                "userName": "admin"
            }
            ```
            """, hidden = true)
    @PostMapping("/wechat/approve")
    public Result<String> wechatApprove(@RequestBody ApproveFullPathCodeDTO dto) {
        SubmitApproveDTO approveDTO = JacksonUtil.convertObject(dto, SubmitApproveDTO.class);
        if (StringUtils.isBlank(approveDTO.getUserName())) {
            approveDTO.setUserName(getUsername());
        }
        approveDTO.setApproveType(IsApproveEnum.WECHAT.getCode());
        return Result.success(approveTemplateService.wechatApprove(approveDTO));
    }

    /**
     * 提交审批
     *
     * @return
     */
    @Operation(summary = "提交审批", description = """
            附件说明：每个附件大小必须大于5字节，小于20MB，一个审批单最多6个附件
            工单提交生效审批示例：
            ```js
            {
                // 工单生效审批配置的全路径编码
                "fullPathCode": "workOrder.releasedApprove",
                // 工单号
                "orderNumber": "GD20251111001",
                // 工单对象(即WorkOrderEntity)
                "orderObject": {
                    // 工单号
                    "workOrderNumber": "GD20251111001",
                    // 物料编码
                    "materialCode": "WL20251105002",
                    // 附件列表
                    "appendixEntities": [
                        {
                            // 附件名称
                            "fileName": "图片.png",
                            // 附件地址
                            "filePath": "group1/dfs/20251103100207657.png"
                        }
                    ]
                    // 更多工单信息
                    ...
                },
                // 提交人账号
                "userName": "admin",
                // 审批类型，0关闭,1:系统审批,2:企微审批(若未指定，则取审批配置的值)
                "approveType": null,
                // 审批人账号，系统审批时必填
                "approverId": "admin",
            }
            ```
            """)
    @PostMapping("/submit/approve")
    public Result<String> submitApprove(@RequestBody @Validated SubmitApproveDTO dto) {
        if (StringUtils.isBlank(dto.getUserName())) {
            dto.setUserName(getUsername());
        }
        return Result.success(approveTemplateService.submitApprove(dto));
    }

    /**
     * 上传文件到企微
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "file", description = "文件", required = true),
            @Parameter(name = "type", description = "文件类型，image图片（最大10M），file普通文件（最大20M）", required = true)
    })
    @Operation(summary = "上传文件到企微", description = "上传文件到企微", hidden = true)
    @PostMapping("/wechat/upload")
    public Result<String> wechatUpload(MultipartFile file, @RequestParam String type) {
        String id = approveTemplateService.wechatUpload(file, type);
        return Result.success(id);
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "企微审批kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_value_chain_state
            kafka消息method参数说明：
            weChat.approvalResult：审批申请结束通知""",
            parameters = {
                    @Parameter(name = "topic", description = "event_value_chain_state"),
                    @Parameter(name = "审批申请结束通知", description = "weChat.approvalResult")
            })
    @GetMapping("/wechat/kafka/message")
    public KafkaMessageResult<NewMessageEntity<ApproveRecordEntity>> message2() {
        return KafkaMessageResult.success();
    }


}
