package utils;

import model.User;

/**
 * Holds the currently authenticated user for the lifetime of the desktop
 * session. A simple Singleton - there is exactly one logged-in user per
 * running instance of the application, mirroring how a web app would use
 * an HttpSession.
 */
public final class SessionManager {

    private static User currentUser;

    private SessionManager() { }

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isSupervisor() {
        return currentUser != null && currentUser.isSupervisor();
    }
}
