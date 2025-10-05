package fr.umlv.m1;

import org.hibernate.dialect.Dialect;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolver;
import org.hibernate.community.dialect.PostgreSQLLegacyDialect;

public class DialectCheck {
  public static void main(String[] args) throws Exception {
    Class.forName("org.hibernate.community.dialect.DuckDBDialect");
    System.out.println("DuckDBDialect trouvé !");
  }
}