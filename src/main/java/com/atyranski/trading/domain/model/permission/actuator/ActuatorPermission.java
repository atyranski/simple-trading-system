package com.atyranski.trading.domain.model.permission.actuator;

import com.atyranski.trading.domain.model.permission.ApplicationPermission;
import lombok.Getter;
import org.jspecify.annotations.NonNull;

@Getter
public enum ActuatorPermission implements ApplicationPermission {

    HEALTH("app.actuator.health.get"),
    INFO("app.actuator.info.get"),
    PROMETHEUS("app.actuator.prometheus.get");

    private final String id;

    ActuatorPermission(String id) {
        this.id = id;
    }

    @NonNull
    @Override
    public String getAuthority() {
        return id;
    }
}
