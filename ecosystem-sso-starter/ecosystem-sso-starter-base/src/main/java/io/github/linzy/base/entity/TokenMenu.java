package io.github.linzy.base.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenMenu {

    /**
     * ID
     */
    private Long id;
    /**
     * 父ID
     */
    private Long parentId;
    /**
     * 图标
     */
    private String icon;
    /**
     * 名称
     */
    private String name;
    /**
     * 权限URL
     */
    private String url;

}