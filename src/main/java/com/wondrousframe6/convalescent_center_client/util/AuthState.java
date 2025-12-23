package com.wondrousframe6.convalescent_center_client.util;

public class AuthState {

    private static String token;
    private static String role;

    public static void setToken(String t) {
        token = t;
    }

    public static String getToken() {
        return token;
    }

    public static void setRole(String r) {
        role = r;
    }

    public static boolean hasRole(String requiredRole) {
        return role != null && role.equals(requiredRole);
    }

    public static void clearAuthState() {
        token = null;
        role = null;
    }
}