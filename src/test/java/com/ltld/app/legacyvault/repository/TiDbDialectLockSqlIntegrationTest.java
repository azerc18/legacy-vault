package com.ltld.app.legacyvault.repository;

import com.ltld.app.legacyvault.integration.MySqlTestContainer;
import org.hibernate.resource.jdbc.spi.StatementInspector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Với TiDbMySqlDialect, SQL khóa dòng sinh ra phải kết thúc bằng "for update" và không có "for update of <alias>"
 * (TiDB coi alias là tên bảng). Bắt SQL thật qua StatementInspector.
 */
@SpringBootTest(properties = {
        "security.jwt.secret=integration-test-secret-key-at-least-32-bytes!!",
        "app.security.crypto.master-key=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "spring.mail.username=test@example.com",
        "spring.mail.password=test",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.dms.scheduler.enabled=false",
        "spring.jpa.properties.hibernate.dialect=com.ltld.app.legacyvault.config.TiDbMySqlDialect",
        "spring.jpa.properties.hibernate.session_factory.statement_inspector="
                + "com.ltld.app.legacyvault.repository.TiDbDialectLockSqlIntegrationTest$CapturingInspector"
})
class TiDbDialectLockSqlIntegrationTest extends MySqlTestContainer {

    static final List<String> CAPTURED = new CopyOnWriteArrayList<>();

    public static class CapturingInspector implements StatementInspector {
        @Override
        public String inspect(String sql) {
            CAPTURED.add(sql);
            return sql;
        }
    }

    @Autowired private UserRepository userRepository;
    @Autowired private TransactionTemplate tx;

    @BeforeEach
    void clear() {
        CAPTURED.clear();
    }

    @Test
    void lockQueryHasNoForUpdateOfAlias() {
        tx.executeWithoutResult(s -> userRepository.findByEmailForUpdate("nobody@example.com"));

        List<String> locking = CAPTURED.stream().filter(q -> q.toLowerCase().contains("for update")).toList();
        assertThat(locking).isNotEmpty();
        assertThat(locking).allSatisfy(q -> {
            assertThat(q.toLowerCase()).doesNotContain("for update of");
            assertThat(q.toLowerCase().trim()).endsWith("for update");
        });
    }
}
