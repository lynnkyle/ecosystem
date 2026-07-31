package io.github.linzy.base.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenPermission {

    /**
     * 用户已分配的权限
     */
    private Set<String> permissionSet;

    /**
     * 用户未分配的权限（用于隐藏前端菜单和按钮）
     */
    private Set<String> noPermissionSet;

    /**
     * 用户已分配权限的菜单
     */
    private List<TokenMenu> menuList;

}
