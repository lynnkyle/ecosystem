package io.github.linzy.server.manager;

import io.github.linzy.base.lifecycle.LifeCycleManager;
import io.github.linzy.server.entity.CodeContent;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public abstract class AbstractCodeManager implements LifeCycleManager<CodeContent> {

    private int timeout;

    public String create(String tgt, String clientId) {
        String code = "Code-" + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
        create(code, new CodeContent(tgt, code, clientId));
        return code;
    }

}
