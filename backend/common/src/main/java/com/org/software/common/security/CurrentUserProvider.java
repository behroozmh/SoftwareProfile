package com.org.software.common.security;

import java.util.Set;

public interface CurrentUserProvider {

    String username();

    Set<String> roles();
}
