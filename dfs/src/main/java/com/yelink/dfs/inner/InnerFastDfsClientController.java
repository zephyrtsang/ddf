package com.yelink.dfs.inner;

import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfscommon.api.dfs.InnerFastDfsClientInterface;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author sunwu
 * @Date 2022/9/12 10:03
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerFastDfsClientController implements InnerFastDfsClientInterface {
    private final FastDfsClientService fastDfsClientService;


    @Override
    public byte[] getFileByUrl(String url) {
        return fastDfsClientService.getFileStream(url);
    }
}
