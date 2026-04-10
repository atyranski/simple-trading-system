package com.atyranski.trading.domain.util;

import com.atyranski.trading.domain.model.permission.ApplicationPermission;
import lombok.experimental.UtilityClass;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@UtilityClass
public class PermissionUtils {

    @SafeVarargs
    public static String[] toRoleArray(Set<ApplicationPermission>... sets) {
        final Set<String> result = new HashSet<>();

        if (Objects.nonNull(sets)) {
            Arrays.stream(sets)
                    .filter(Objects::nonNull)
                    .map(set -> set.stream()
                            .map(ApplicationPermission::getId)
                            .collect(Collectors.toSet()))
                    .forEach(result::addAll);
        }

        return result.toArray(new String[sets.length]);
    }
}
