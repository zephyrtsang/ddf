package com.yelink.dfs.open.v1.notice;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.notice.InfoNoticeConfigEntity;
import com.yelink.dfs.entity.notice.NoticeFieldInfoEntity;
import com.yelink.dfs.entity.notice.NoticeLevelRelationConfigEntity;
import com.yelink.dfs.entity.notice.NoticeTypePlaceholderEntity;
import com.yelink.dfs.open.v1.aksk.dto.OpenApiDTO;
import com.yelink.dfs.open.v1.notice.dto.InfoNoticeConfigInsertDTO;
import com.yelink.dfs.open.v1.notice.dto.NoticeAddDTO;
import com.yelink.dfs.open.v1.notice.dto.NoticeFieldInfoInsertDTO;
import com.yelink.dfs.open.v1.notice.dto.NoticeFieldInfoUpdateDTO;
import com.yelink.dfs.open.v1.notice.dto.NoticeLevelRelationConfigInsertDTO;
import com.yelink.dfs.open.v1.notice.dto.NoticeLevelRelationConfigUpdateDTO;
import com.yelink.dfs.open.v1.notice.dto.NoticeSelectDTO;
import com.yelink.dfs.open.v1.notice.dto.NoticeTypePlaceholderInsertDTO;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.notice.NoticeFieldInfoService;
import com.yelink.dfs.service.notice.NoticeLevelRelationConfigService;
import com.yelink.dfs.service.notice.NoticeTypePlaceholderService;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfscommon.constant.OpenApiEnum;
import com.yelink.dfscommon.dto.AppMessageDTO;
import com.yelink.dfscommon.dto.dfs.DirectNoticeConfigBuilder;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.dto.dfs.NoticeConfigDTO;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.common.PushProxyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/5/7 17:52
 */
@Tag(name = "配置中心/V1/消息通知")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/notice")
public class InfoNoticeOpenController extends BaseController {

    private PushProxyService pushProxyService;
    private InfoNoticeConfigService infoNoticeConfigService;
    private final OpenApiConfigService openApiConfigService;
    private NoticeLevelRelationConfigService noticeLevelRelationConfigService;
    private NoticeFieldInfoService noticeFieldInfoService;
    private NoticeTypePlaceholderService noticeTypePlaceholderService;

    /**
     * 推送dfs消息至精致平台
     *
     * @return
     */
    @Operation(summary = "推送dfs消息至精致平台", description = "推送消息至精致平台")
    @PostMapping("/jingzhi/add")
    public Result jingzhiNoticeAdd(@RequestBody NoticeAddDTO noticeAddDTO) {
        // 创建dfs服务名，用于推送消息至精致平台
        String serviceId = pushProxyService.getServiceIdByDfsService();
        AppMessageDTO messageDTO = AppMessageDTO.builder()
                .serviceNumId(serviceId)
                .data(Constant.DFS_SERVICE_NICK_NAME)
                .userIds(noticeAddDTO.getUserNames())
                .description(AppMessageDTO.getDescriptionByMsg(noticeAddDTO.getMessage()))
                .build();
        log.info("给" + noticeAddDTO.getUserNames() + "发送消息:" + noticeAddDTO.getMessage());
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .sendReqObject(messageDTO)
                .modelCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getModelCode())
                .interfaceCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getInterfaceCode())
                .build();
        openApiConfigService.callOpenUrl(openApiDTO);
//        appsInterface.pushMessage(appsService.getToken(), messageDTO);
        return Result.success();
    }

    /**
     * 获取消息通知类型层级树列表
     */
    @Operation(summary = "获取消息通知类型层级树列表", description = "获取消息通知类型层级树列表")
    @GetMapping("/info_notice/type/level/tree")
    public Result<List<NoticeLevelRelationConfigEntity>> getInfoNoticeTypeLevelTree() {
        List<NoticeLevelRelationConfigEntity> levelTree = infoNoticeConfigService.getLevelTree();
        return Result.success(levelTree);
    }

    /**
     * 获取消息通知配置列表
     *
     * @param selectDTO 查询条件
     */
    @Operation(summary = "获取消息通知配置列表", description = "获取消息通知配置列表")
    @PostMapping("/info_notice/list")
    public Result<PageResult<InfoNoticeConfigEntity>> sendCirculationNotice(@RequestBody NoticeSelectDTO selectDTO) {
        Page<InfoNoticeConfigEntity> page = infoNoticeConfigService.getList(selectDTO.getCurrent(), selectDTO.getSize(), selectDTO.getNoticeType(), selectDTO.getState());
        return Result.success(page);
    }

    /**
     * 根据通知配置，发送消息通知至精致平台
     *
     * @param noticeConfigBuilder 消息对象
     */
    @Operation(summary = "根据通知配置，发送消息通知至精致平台（旧）", description = "根据通知配置，发送消息通知至精致平台（旧）")
    @PostMapping("/circulate/send")
    public Result sendCirculationNotice(@RequestBody NoticeConfigBuilder noticeConfigBuilder) {
        infoNoticeConfigService.sendInfoNotice(noticeConfigBuilder);
        return Result.success();
    }

    /**
     * 根据通知配置，发送消息通知至精致平台
     *
     * @param dto 消息对象
     */
    @Operation(summary = "根据通知配置，发送消息通知至精致平台", description = "根据通知配置，发送消息通知至精致平台")
    @PostMapping("/send")
    public Result sendCirculationNotice2(@RequestBody NoticeConfigDTO dto) {
        infoNoticeConfigService.sendInfoNotice(JacksonUtil.convertObject(dto, NoticeConfigBuilder.class));
        return Result.success();
    }

    /**
     * 直接发送消息通知至精致平台
     *
     * @param builder 消息对象
     */
    @Operation(summary = "直接发送消息通知至精致平台", description = "直接发送消息通知至精致平台")
    @PostMapping("/direct/circulate/send")
    public Result directSendCirculationNotice(@RequestBody DirectNoticeConfigBuilder builder) {
        infoNoticeConfigService.sendMessage(builder.getUsernames(), builder.getMessage(), builder.getAppId(), builder.getUrlParam(), builder.getContentTitle());
        return Result.success();
    }

    /**
     * 新增消息类型
     *
     * @param
     * @return
     */
    @Operation(summary = "新增消息类型", description = "新增消息类型")
    @PostMapping("/type/add")
    public Result addType(@RequestBody List<NoticeLevelRelationConfigInsertDTO> dtos) {
        List<NoticeLevelRelationConfigEntity> list = JacksonUtil.convertArray(dtos, NoticeLevelRelationConfigEntity.class);
        noticeLevelRelationConfigService.saveBatch(list);
        return Result.success();
    }

    /**
     * 更新消息类型
     *
     * @param
     * @return
     */
    @Operation(summary = "更新消息类型", description = "更新消息类型")
    @PostMapping("/type/update")
    public Result updateType(@RequestBody List<NoticeLevelRelationConfigUpdateDTO> dtos) {
        List<NoticeLevelRelationConfigEntity> list = JacksonUtil.convertArray(dtos, NoticeLevelRelationConfigEntity.class);
        noticeLevelRelationConfigService.updateBatchById(list);
        return Result.success();
    }

    /**
     * 新增消息占位符字段
     *
     * @param
     * @return
     */
    @Operation(summary = "新增消息占位符字段", description = "新增消息占位符字段")
    @PostMapping("/field/add")
    public Result addField(@RequestBody List<NoticeFieldInfoInsertDTO> dtos) {
        List<NoticeFieldInfoEntity> list = JacksonUtil.convertArray(dtos, NoticeFieldInfoEntity.class);
        noticeFieldInfoService.saveBatch(list);
        return Result.success();
    }

    /**
     * 更新消息占位符字段
     *
     * @param
     * @return
     */
    @Operation(summary = "更新消息占位符字段", description = "更新消息占位符字段")
    @PostMapping("/field/update")
    public Result updateField(@RequestBody List<NoticeFieldInfoUpdateDTO> dtos) {
        List<NoticeFieldInfoEntity> list = JacksonUtil.convertArray(dtos, NoticeFieldInfoEntity.class);
        noticeFieldInfoService.updateBatchById(list);
        return Result.success();
    }

    /**
     * 新增消息类型替代符关联
     *
     * @param
     * @return
     */
    @Operation(summary = "新增消息类型替代符关联", description = "新增消息类型替代符关联")
    @PostMapping("/type/placeholder/add")
    public Result addTypePlaceholder(@RequestBody List<NoticeTypePlaceholderInsertDTO> dtos) {
        List<NoticeTypePlaceholderEntity> list = JacksonUtil.convertArray(dtos, NoticeTypePlaceholderEntity.class);
        noticeTypePlaceholderService.saveBatch(list);
        return Result.success();
    }

    /**
     * 新增消息通知配置
     *
     */
    @Operation(summary = "新增消息通知配置", description = "新增消息通知配置")
    @PostMapping("/config/add")
    public Result<?> addInfoNoticeConfig(@RequestBody InfoNoticeConfigInsertDTO dto) {
        infoNoticeConfigService.addConfigOpen(dto);
        return Result.success();
    }
}
