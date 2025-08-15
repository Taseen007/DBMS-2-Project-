package com.iut.bbms.util;

import java.sql.*;
import javax.sql.DataSource;

public class Db {
    public static void closeQuietly(AutoCloseable c) {
        if (c != null) try { c.close(); } catch (Exception ignored) {}
    }
    public static void rollbackQuietly(Connection c) {
        if (c != null) try { c.rollback(); } catch (Exception ignored) {}
    }
}
