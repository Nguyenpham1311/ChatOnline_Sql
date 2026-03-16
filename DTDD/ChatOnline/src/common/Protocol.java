package common;

public class Protocol {

    // =========================
    // CLIENT -> SERVER
    // =========================

    // Authentication
    public static final String LOGIN = "LOGIN";           // LOGIN|username|password
    public static final String REGISTER = "REGISTER";     // REGISTER|username|password|email
    public static final String LOGOUT = "LOGOUT";         // LOGOUT

    // User list
    public static final String LIST = "LIST";             // LIST

    // Chat
    public static final String SEND = "SEND";             // SEND|peerId|base64Message
    public static final String HISTORY = "HISTORY";       // HISTORY|peerId|offset

    // Admin
    public static final String ADMIN_LIST = "ADMIN_LIST";       // ADMIN_LIST
    public static final String ADMIN_DELETE = "ADMIN_DELETE";   // ADMIN_DELETE|userId



    // =========================
    // SERVER -> CLIENT
    // =========================

    // Common
    public static final String OK = "OK";                 // OK|LOGIN|id|username|role
    public static final String ERR = "ERR";               // ERR|message

    // User list
    public static final String USERS = "USERS";           // USERS (reset list)
    public static final String USER = "USER";             // USER|id|username|role|online

    // Chat message realtime
    public static final String MSG = "MSG";               // MSG|msgId|fromId|toId|time|base64Message

    // Chat history (server trả từng dòng)
    public static final String HISTORY_ROW = "HIS";       // HIS|peerId|fromId|toId|time|base64Message

    // Admin
    public static final String ADMIN_USER = "ADMIN_USER";         // ADMIN_USER|id|username|role|online|lastSeen
    public static final String ADMIN_DELETED = "ADMIN_DELETED";   // ADMIN_DELETED|id
    public static final String ADMIN_ERR = "ADMIN_ERR";           // ADMIN_ERR|message
}