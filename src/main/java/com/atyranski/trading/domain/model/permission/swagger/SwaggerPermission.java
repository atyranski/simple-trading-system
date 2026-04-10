package com.atyranski.trading.domain.model.permission.swagger;

import com.atyranski.trading.domain.model.permission.ApplicationPermission;
import lombok.Getter;
import org.jspecify.annotations.NonNull;

@Getter
public enum SwaggerPermission implements ApplicationPermission {

    API_DOCS("app.swagger.api-docs.get"),
    UI("app.swagger.ui.get");

    private final String id;

    SwaggerPermission(String id) {
        this.id = id;
    }

    @NonNull
    @Override
    public String getAuthority() {
        return id;
    }
}
