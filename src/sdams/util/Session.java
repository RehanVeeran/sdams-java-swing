package sdams.util;

import sdams.model.User;

public final class Session {

    private static User currentUser;

    private Session() { }

    public static void setCurrentUser(User user) { currentUser = user; }

    public static User getCurrentUser() { return currentUser; }

    public static void clear() { currentUser = null; }       // logout

    public static boolean isLoggedIn() { return currentUser != null; }
}