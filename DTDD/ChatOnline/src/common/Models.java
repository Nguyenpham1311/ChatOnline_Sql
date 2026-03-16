package common;

public class Models {
    public static class UserItem {
        public final int id;
        public final String username;
        public final String role;
        public final boolean online;
        public final String lastSeen;

        public UserItem(int id, String username, String role, boolean online, String lastSeen) {
            this.id = id;
            this.username = username;
            this.role = role;
            this.online = online;
            this.lastSeen = lastSeen;
        }

        @Override
        public String toString() {
            return username;
        }
    }
}
