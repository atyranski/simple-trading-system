package com.atyranski.trading.domain.model.permission.actuator;

import com.atyranski.trading.domain.model.permission.ApplicationPermission;
import com.atyranski.trading.domain.model.permission.ApplicationRole;
import lombok.Getter;

import java.util.Set;

@Getter
public enum ActuatorRole implements ApplicationRole {

    VIEWER(
            "role/app.actuator.viewer",
            "Actuator Viewer",
            Set.of(
                    ActuatorPermission.HEALTH,
                    ActuatorPermission.INFO,
                    ActuatorPermission.PROMETHEUS
            )
    );

    private final String id;
    private final String displayName;
    private final Set<ApplicationPermission> permissions;

    ActuatorRole(String id, String displayName, Set<ApplicationPermission> permissions) {
        this.id = id;
        this.displayName = displayName;
        this.permissions = permissions;
    }
}
