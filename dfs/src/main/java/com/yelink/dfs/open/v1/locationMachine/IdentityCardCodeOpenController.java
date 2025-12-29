package com.yelink.dfs.open.v1.locationMachine;


import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.locationMachine.dto.IdentityCardCodeOpenSelectDTO;
import com.yelink.dfs.service.code.IdentityCardCodeService;
import com.yelink.dfscommon.dto.dfs.IdentityCardCodeDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.IdentityCardCodeEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 条码身份牌工位机对外接口
 *
 * @author zhuang
 * @Date 2022/10/19 21:33
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/identity/card/code")
@Tag(name = "工作中心/V1/条码身份牌工位机接口")
public class IdentityCardCodeOpenController extends BaseController {

    private IdentityCardCodeService identityCardCodeService;

    /**
     * 根据身份牌查询关联条码
     *
     * @param
     * @return
     */
    @Parameters({
            @Parameter(name = "identityCard", description = "身份牌")
    })
    @Operation(summary = "根据身份牌查询关联条码", description = "根据身份牌查询关联条码")
    @GetMapping("/get/code")
    public Result<String> getCode(@RequestParam String identityCard) {
        return Result.success(identityCardCodeService.getCode(identityCard));
    }

    /**
     * 根据条码查询身份牌
     *
     * @param
     * @return
     */
    @Parameters({
            @Parameter(name = "code", description = "条码")
    })
    @Operation(summary = "根据条码查询身份牌", description = "根据条码查询身份牌")
    @GetMapping("/get/identityCard")
    public Result<String> getIdentityCard(@RequestParam String code) {
        return Result.success(identityCardCodeService.getIdentityCard(code));
    }

    /**
     * 条码扫码检验
     *
     * @param
     * @return
     */
    @Operation(summary = "条码扫码检验", description = "条码扫码检验")
    @PostMapping("/scanner/check/code")
    public Result scannerCheckCode(@RequestBody IdentityCardCodeDTO dto) {
        identityCardCodeService.scannerCheckCode(dto);
        return Result.success();
    }

    /**
     * 身份牌扫码检查
     *
     * @param
     * @return
     */
    @Parameters({
            @Parameter(name = "identityCard", description = "身份牌")
    })
    @Operation(summary = "身份牌扫码检查", description = "身份牌扫码检查")
    @GetMapping("/scanner/check/identityCard")
    public Result scannerCheckIdentityCard(@RequestParam String identityCard) {
        identityCardCodeService.scannerCheckIdentityCard(identityCard);
        return Result.success();
    }

    /**
     * 绑定
     *
     * @param
     * @return
     */
    @Operation(summary = "绑定", description = "绑定")
    @PostMapping("/bind")
    public Result bind(@RequestBody IdentityCardCodeDTO dto) {
        if (StringUtils.isBlank(dto.getUsername())) {
            dto.setUsername(getUsername());
        }
        identityCardCodeService.bind(dto);
        return Result.success();
    }

    /**
     * 解绑
     *
     * @param
     * @return
     */
    @Operation(summary = "解绑", description = "解绑")
    @PostMapping("/unbind")
    public Result unbind(@RequestBody IdentityCardCodeDTO dto) {
        if (StringUtils.isBlank(dto.getUsername())) {
            dto.setUsername(getUsername());
        }
        identityCardCodeService.unbind(dto);
        return Result.success();
    }

    /**
     * 身份牌列表
     *
     * @param
     * @return
     */
    @Operation(summary = "身份牌列表", description = "身份牌列表")
    @PostMapping("/list")
    public Result<PageResult<IdentityCardCodeEntity>> getList(@RequestBody IdentityCardCodeOpenSelectDTO dto) {
        return Result.success(identityCardCodeService.getList(dto));
    }

}
