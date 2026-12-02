package com.ltld.app.legacyvault.config;

import org.hibernate.dialect.MySQLDialect;
import org.hibernate.dialect.RowLockStrategy;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;

/**
 * Dialect cho TiDB (giao thức MySQL). Chỉ bật khi đặt {@code SPRING_JPA_PROPERTIES_HIBERNATE_DIALECT} bằng tên lớp này.
 *
 * <p>TiDB báo phiên bản 8.0.11 nên {@link MySQLDialect} sinh {@code SELECT ... FOR UPDATE OF u1_0} (u1_0 là bí danh bảng)
 * cho mọi {@code @Lock(PESSIMISTIC_WRITE)}. MySQL hiểu bí danh, TiDB coi nó là tên bảng và báo
 * {@code Table 'legacyvault.u1_0' doesn't exist}. Ở đây bỏ mệnh đề {@code OF}: chỉ còn {@code FOR UPDATE}, TiDB hỗ trợ.
 * Lưu ý: hầu hết truy vấn khóa chỉ đọc một bảng nên không đổi ý nghĩa. Riêng hai truy vấn thanh toán trong
 * {@code PaymentTransactionRepository} (findByIdForUpdate, findByGatewayTxnRefForUpdate) có {@code @EntityGraph}
 * nên join thêm {@code users} và {@code subscription_plans}: trên TiDB chúng cũng bị khóa trong lúc xử lý callback
 * thanh toán. Với lưu lượng hiện tại thì chấp nhận được.
 */
public class TiDbMySqlDialect extends MySQLDialect {

    public TiDbMySqlDialect() {
        super();
    }

    public TiDbMySqlDialect(DialectResolutionInfo info) {
        super(info);
    }

    @Override
    public RowLockStrategy getWriteRowLockStrategy() {
        return RowLockStrategy.NONE;
    }

    @Override
    public RowLockStrategy getReadRowLockStrategy() {
        return RowLockStrategy.NONE;
    }
}
