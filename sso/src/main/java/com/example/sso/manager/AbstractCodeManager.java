package com.example.sso.manager;

import com.example.sso.base.LifeCycleManager;
import com.example.sso.manager.entity.CodeContent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class AbstractCodeManager implements LifeCycleManager<CodeContent> {
    private int timeout;

    /**
     * 授权码创建
     */
    public String create(String tgt, String clientId) {
        String code = "Code-" + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
        create(code, new CodeContent(tgt, clientId));
        return code;
    }
}
