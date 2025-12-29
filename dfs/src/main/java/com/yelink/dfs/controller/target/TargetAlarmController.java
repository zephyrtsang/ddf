package com.yelink.dfs.controller.target;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.sys.TableFieldTypeEnum;
import com.yelink.dfs.constant.target.OperatorEnum;
import com.yelink.dfs.constant.target.TargetAlarmRuleTypeEnum;
import com.yelink.dfs.constant.target.TargetAlarmTypeEnum;
import com.yelink.dfs.entity.target.dto.TargetAlarmAddDTO;
import com.yelink.dfs.entity.target.dto.TargetAlarmSelectDTO;
import com.yelink.dfs.entity.target.dto.TargetAlarmUpdateDTO;
import com.yelink.dfs.service.target.TargetAlarmService;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Stream;

/**
 * @author shiqidi
 * 指标告警
 */
@RestController
@RequestMapping("/target/alarm")
@AllArgsConstructor
public class TargetAlarmController extends BaseController {


    private TargetAlarmService targetAlarmService;

    @PostMapping("/list")
    public ResponseData list(@RequestBody @Validated TargetAlarmSelectDTO dto) {
        return success(targetAlarmService.getList(dto));
    }

    @GetMapping("/detail")
    public ResponseData detail(@RequestParam Integer id) {
        targetAlarmService.detail(id);
        return success();
    }


    @PostMapping("/add")
    public ResponseData add(@RequestBody @Validated TargetAlarmAddDTO dto) {
        targetAlarmService.add(dto);
        return success();
    }

    @PostMapping("/update")
    public ResponseData edit(@RequestBody @Validated TargetAlarmUpdateDTO dto) {
        targetAlarmService.edit(dto);
        return success();
    }

    @DeleteMapping("/delete")
    public ResponseData delete(@RequestParam Integer id) {
        targetAlarmService.delete(id);
        return success();
    }

    @GetMapping("/targetAlarmTypeEnum")
    public ResponseData targetAlarmTypeEnum() {
        return success(CommonType.covertToList(TargetAlarmTypeEnum.class));
    }

    @GetMapping("/targetAlarmRuleTypeEnum")
    public ResponseData targetAlarmRuleTypeEnum() {
        return success(CommonType.covertToList(TargetAlarmRuleTypeEnum.class));
    }

    @GetMapping("/operatorEnum")
    public ResponseData operatorEnum(String tableFieldType) {
        if (StringUtils.isNotBlank(tableFieldType) && tableFieldType.equals(TableFieldTypeEnum.VARCHAR.getType())) {
            return success(Stream.of(OperatorEnum.EQ, OperatorEnum.NE).map(
                    e -> CommonType.builder().code(e.getCode()).name(e.getName()).build()
            ).toList());
        }
        return success(CommonType.covertToList(OperatorEnum.class));
    }


}
