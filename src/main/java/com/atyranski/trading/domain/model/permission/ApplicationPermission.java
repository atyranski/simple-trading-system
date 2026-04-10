package com.atyranski.trading.domain.model.permission;

import org.springframework.security.core.GrantedAuthority;

public interface ApplicationPermission extends GrantedAuthority {

    String getId();

}
