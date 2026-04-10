package com.atyranski.trading.domain.model.permission.swagger;

import com.atyranski.trading.domain.model.permission.ApplicationPermission;
import com.atyranski.trading.domain.model.permission.ApplicationRole;
import lombok.Getter;

import java.util.Set;

@Getter
public enum SwaggerRole implements ApplicationRole {

    VIEWER(
            "role/app.swagger.viewer",
            "SwaggerUI Viewer",
            Set.of(
                    SwaggerPermission.API_DOCS,
                    SwaggerPermission.UI
            )
    );

    private final String id;
    private final String displayName;
    private final Set<ApplicationPermission> permissions;

    SwaggerRole(String id, String displayName, Set<ApplicationPermission> permissions) {
        this.id = id;
        this.displayName = displayName;
        this.permissions = permissions;
    }
}
