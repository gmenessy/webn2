package com.achtenmann.planner.domain;

public class Agent {
    private String id;
    private String name;
    private String role;
    private String focus;
    private String style;
    private boolean isTenthMan;

    public Agent() {}

    public Agent(String id, String name, String role, String focus, String style, boolean isTenthMan) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.focus = focus;
        this.style = style;
        this.isTenthMan = isTenthMan;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getFocus() {
        return focus;
    }

    public void setFocus(String focus) {
        this.focus = focus;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    public boolean isTenthMan() {
        return isTenthMan;
    }

    public void setTenthMan(boolean tenthMan) {
        isTenthMan = tenthMan;
    }
}
