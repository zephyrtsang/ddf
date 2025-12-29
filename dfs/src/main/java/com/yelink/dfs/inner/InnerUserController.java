package com.yelink.dfs.inner;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.api.dfs.UserInterface;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author xiong
 * @Date 2022/1/7 12:01
 */
@AllArgsConstructor
@RestController
public class InnerUserController extends BaseController implements UserInterface {

    private SysUserService userService;

    @Override
    public ResponseData getUserName() {
        Object username = getUsername();
        return ResponseData.success(username);
    }

    @Override
    public ResponseData originGetUserName() {
        Object username = getUsername();
        return ResponseData.success(username);
    }

    @Override
    public ResponseData getUserNickName(String userName) {
        Object nickname = userService.getNicknameByUsername(userName);
        return ResponseData.success(nickname);
    }

    @Override
    public ResponseData getUserNickNameMap(List<String> userNames) {
        if (CollectionUtils.isEmpty(userNames)) {
            return ResponseData.success(new HashMap<>());
        }
        String[] array = userNames.toArray(new String[userNames.size()]);
        List<SysUserEntity> entities = userService.selectByUsernames(array);
        Map<String, String> map = entities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        return ResponseData.success(map);
    }

    @Override
    public ResponseData getUserList() {
        List<SysUserEntity> entities = userService.lambdaQuery().eq(SysUserEntity::getEnabled, Constant.ENABLE).list();
        return ResponseData.success(entities);
    }

    @Override
    public ResponseData getUserByUsername(String username) {
        SysUserEntity userEntity = userService.lambdaQuery().eq(SysUserEntity::getUsername, username).one();
        return ResponseData.success(userEntity);
    }

    @Override
    public ResponseData selectByUsernames(String[] usernames) {
        return success(userService.selectByUsernames(usernames));
    }

    @Override
    public ResponseData selectByIds(List<Integer> userIds) {
        List<SysUserEntity> sysUserEntities = userService.selectListByIdList(userIds);
        return success(sysUserEntities);
    }

    @Override
    public ResponseData listUserLikeNick(String nickName) {
        List<SysUserEntity> sysUserEntities = new ArrayList<>();
        if (StringUtils.isNotEmpty(nickName)) {
            sysUserEntities = userService.lambdaQuery().like(SysUserEntity::getNickname, nickName).list();
        }
        return ResponseData.success(sysUserEntities);
    }

    @Override
    public ResponseData listUserLikePhone(String phone) {
        return ResponseData.success(userService.lambdaQuery().like(StringUtils.isNotEmpty(phone), SysUserEntity::getMobile, phone).list());
    }

    @Override
    public ResponseData selectList() {
        return ResponseData.success(userService.selectList());
    }

    @Override
    public ResponseData getSignatureUrlByUsername(String userName) {
        Object nickname = userService.getSignatureUrlByUsername(userName);
        return ResponseData.success(nickname);
    }

    @Override
    public ResponseData getSignatureUrlMap(List<String> userNames) {
        Map<String, String> map = userService.getSignatureUrlMap(userNames);
        return ResponseData.success(map);
    }

}
