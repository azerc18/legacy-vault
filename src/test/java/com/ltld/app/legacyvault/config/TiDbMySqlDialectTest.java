package com.ltld.app.legacyvault.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.hibernate.dialect.MySQLDialect;
import org.hibernate.dialect.RowLockStrategy;
import org.junit.jupiter.api.Test;

class TiDbMySqlDialectTest {

    @Test
    void tidbDialectDoesNotRenderForUpdateOfAlias() {
        TiDbMySqlDialect dialect = new TiDbMySqlDialect();
        assertEquals(RowLockStrategy.NONE, dialect.getWriteRowLockStrategy());
        assertEquals(RowLockStrategy.NONE, dialect.getReadRowLockStrategy());
    }

    @Test
    void tidbDialectIsAMySqlDialect() {
        assertEquals(true, new TiDbMySqlDialect() instanceof MySQLDialect);
    }
}
