package com.uibuilder.application.authorization.permission.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class CreatePermissionOutput {

    private Long id;
    private String displayName;
    private String name;
}
