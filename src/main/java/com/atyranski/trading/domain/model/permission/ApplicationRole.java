package com.atyranski.trading.domain.model.permission;

import java.util.Set;

public interface ApplicationRole {

    String getId();

    String getDisplayName();

    Set<? extends ApplicationPermission> getPermissions();

}
