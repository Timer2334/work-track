package org.timer2334.worktrack.model.enums;

public enum Role {
    EMPLOYEE,
    ENGINEER,
    MANAGER,
    ADMIN;

    public String asAuthority() {
        return "ROLE_" + name();
    }
}
