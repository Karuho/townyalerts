package dev.dynadev.townyalerts.storage;
import java.sql.Driver;
/** Invoked after packaging; it loads the shaded driver without making a network connection. */
public final class PackagedMariaDbDriverSmoke {
 public static void main(String[] args)throws Exception{Class<?> type=Class.forName("org.mariadb.jdbc.Driver");Driver driver=(Driver)type.getDeclaredConstructor().newInstance();if(!driver.acceptsURL("jdbc:mariadb://127.0.0.1:3306/townyalerts"))throw new IllegalStateException("MariaDB driver rejected its URL scheme");System.out.println("PACKAGED_MARIADB_DRIVER=true");}
}
