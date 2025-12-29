package com.yelink.dfs.open.v1.model;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.CompanyEntity;
import com.yelink.dfs.open.v1.model.dto.AreaDetailDTO;
import com.yelink.dfs.open.v1.model.dto.AreaInsertDTO;
import com.yelink.dfs.open.v1.model.dto.AreaSelectDTO;
import com.yelink.dfs.open.v1.model.dto.AreaUpdateDTO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.model.AreaService;
import com.yelink.dfs.service.model.CompanyService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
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
 * @description: 厂区信息接口
 * @author: yejiarun
 * @time: 2020/12/09
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/areas")
@Tag(name = "工作中心/V1/厂区信息接口")
public class AreaOpenController extends BaseController {

    private AreaService areaService;
    private RedisTemplate redisTemplate;
    private MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private CompanyService companyService;


    /**
     * 分页条件查询厂区列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "分页条件查询厂区列表")
    @PostMapping("/list")
    public Result<PageResult<AreaEntity>> list(@RequestBody AreaSelectDTO dto) {
        Page<AreaEntity> list = areaService.list(dto);
        return Result.success(list);
    }

    /**
     * 通过Id查询厂区信息
     *
     * @param id
     * @return
     */
    @Operation(summary = "通过Id查询厂区信息")
    @Parameter(name = "id", description = "工厂ID", required = true)
    @GetMapping("/select/{id}")
    public Result<AreaEntity> selectById(@PathVariable Integer id) {
        AreaEntity entity = areaService.detail(id);
        return Result.success(entity);
    }

    /**
     * 通过编码查询厂区信息
     *
     * @return
     */
    @Operation(summary = "通过编码查询厂区信息")
    @PostMapping("/select")
    public Result<AreaEntity> selectById(@RequestBody AreaDetailDTO param) {
        AreaEntity areaEntity = areaService.lambdaQuery().eq(AreaEntity::getAcode, param.getCode()).one();
        if (Objects.isNull(areaEntity)) {
            return Result.success();
        }
        return Result.success(areaService.detail(areaEntity.getAid()));
    }

    /**
     * 添加厂区信息(并绑定员工信息)
     *
     * @param dto
     * @return
     */
    @Operation(summary = "添加厂区信息(并绑定员工信息)", description = "返回状态码说明：\n" +
            "5108：所填写厂区名称已存在\n" +
            "5106：所填写厂区编号已存在\n" +
            "1208：操作此条数据失败")
    @PostMapping("/insert")
    public Result add(@RequestBody @Valid AreaInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        AreaEntity entity = JacksonUtil.convertObject(dto, AreaEntity.class);
        entity.setCreateTime(new Date());
        entity.setUpdateTime(new Date());
        areaService.addEntity(entity);
        return Result.success(entity.getAid());
    }

    /**
     * 更新厂区信息
     *
     * @param dto
     * @return
     */
    @Operation(summary = "更新厂区信息", description = "返回状态码说明：\n" +
            "5102：厂区修改失败")
    @PutMapping("/update")
    public Result update(@RequestBody @Valid AreaUpdateDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        AreaEntity entity = JacksonUtil.convertObject(dto, AreaEntity.class);
        entity.setUpdateTime(new Date());
        entity.setCid(companyService.lambdaQuery().eq(CompanyEntity::getCname, dto.getCname()).one().getCid());
        boolean update = areaService.updateById(entity);
        redisTemplate.delete(redisTemplate.keys(RedisKeyPrefix.INSTANCE_TREE + "*"));
        //推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.AREA_UPDATE_MESSAGE);
        if (update) {
            return Result.success();
        } else {
            return Result.fail(RespCodeEnum.AREA_FAIL2UP);
        }
    }

    /**
     * 通过Id删除厂区信息
     *
     * @param id
     * @return
     */
    @Operation(summary = "通过Id删除厂区信息", description = "返回状态码说明：\n" +
            "5104：厂区下存在未删除的车间\n" +
            "1208：操作此条数据失败")
    @Parameter(name = "id", description = "工厂ID", required = true)
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        areaService.deleteById(id, null);
        return Result.success();
    }

    /**
     * 查询所有厂区列表
     *
     * @return
     */
    @Operation(summary = "查询所有厂区列表")
    @GetMapping("/selectAll")
    public Result<List<AreaEntity>> list() {
        List<AreaEntity> list = areaService.list();
        return Result.success(list);
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            area.add：新增厂区
            area.update：更新厂区
            area.delete：删除厂区""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增厂区", description = "area.add"),
                    @Parameter(name = "更新厂区", description = "area.update"),
                    @Parameter(name = "删除厂区", description = "area.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<AreaEntity>> message() {
        return KafkaMessageResult.success();
    }

}
