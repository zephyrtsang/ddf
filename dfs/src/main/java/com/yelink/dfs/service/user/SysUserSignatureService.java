package com.yelink.dfs.service.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.user.SysUserSignatureEntity;
import com.yelink.dfscommon.entity.common.FileModel;

import java.io.IOException;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 16:01
 */
public interface SysUserSignatureService extends IService<SysUserSignatureEntity> {

    List<SysUserSignatureEntity> list(Boolean isSignature);

    void importExcel(List<FileModel> unzip, FileModel excelFile, String username) throws IOException;

    SysUserSignatureEntity selectById(Integer id);

    SysUserSignatureEntity selectByUsername(String userName);

    /**
     * 根据用户名获取用户签名信息
     *
     * @param userName
     * @return
     */
    String getSignatureUrlByUsername(String userName);

    /**
     * 通过用户名查询用户签名
     *
     * @param usernames 用户名,不传查全部
     * @return Map<String, String>, key:用户名,value:用户签名
     */
    Map<String, String> getSignatureUrlMap(List<String> usernames);

}
