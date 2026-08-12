package dev.dynadev.townyalerts.storage;
import java.sql.*;
/** Invoked after packaging to prove the shaded driver and its native library open successfully. */
public final class PackagedSQLiteSmoke {
 public static void main(String[] args)throws Exception{Class.forName("org.sqlite.JDBC");try(Connection c=DriverManager.getConnection("jdbc:sqlite::memory:");Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT 1")){if(!r.next()||r.getInt(1)!=1)throw new IllegalStateException("SQLite smoke query failed");System.out.println("PACKAGED_SQLITE=true");}}
}
