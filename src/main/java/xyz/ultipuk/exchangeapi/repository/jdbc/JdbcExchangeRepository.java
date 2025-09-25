package xyz.ultipuk.exchangeapi.repository.jdbc;

import xyz.ultipuk.exchangeapi.repository.ExchangeRepository;
import xyz.ultipuk.exchangeapi.repository.jdbc.exception.JdbcRepositoryException;
import xyz.ultipuk.exchangeapi.repository.model.Currency;
import xyz.ultipuk.exchangeapi.repository.model.Exchange;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcExchangeRepository implements ExchangeRepository {
    private final DataSource source;

    public JdbcExchangeRepository(DataSource source) {
        this.source = source;
    }

    @Override
    public Optional<Exchange> fetchByCodes(String baseCurrencyCode, String targetCurrencyCode) {
        try (
                var connection = source.getConnection();
                var statement = connection.prepareStatement(Query.FetchByCodes)
        ) {
            statement.setString(1, baseCurrencyCode);
            statement.setString(2, targetCurrencyCode);
            statement.execute();
            var cursor = statement.getResultSet();

            if (cursor.next()) {
                return Optional.of(new Exchange(
                        new Currency(
                                cursor.getString("base_code"),
                                cursor.getString("base_full_name"),
                                cursor.getString("base_sign")
                        ),
                        new Currency(
                                cursor.getString("target_code"),
                                cursor.getString("target_full_name"),
                                cursor.getString("target_sign")
                        ),
                        cursor.getBigDecimal("exchange_rate")
                ));
            }

        } catch (SQLException e) {
            throw new JdbcRepositoryException(e);
        }

        return Optional.empty();
    }

    @Override
    public void create(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        try (
                var connection = source.getConnection();
                var statement = connection.prepareStatement(Query.CreateExchange)
        ) {
            connection.setAutoCommit(false);

            statement.setString(1, baseCurrencyCode);
            statement.setString(2, targetCurrencyCode);
            statement.setBigDecimal(3, rate);

            statement.execute();

            connection.commit();
        } catch (SQLException e) {
            throw new JdbcRepositoryException(e);
        }
    }

    @Override
    public void update(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        try (
                var connection = source.getConnection();
                var statement = connection.prepareStatement(Query.UpdateExchange)

        ) {
            connection.setAutoCommit(false);

            statement.setBigDecimal(1, rate);
            statement.setString(2, baseCurrencyCode);
            statement.setString(3, targetCurrencyCode);

            statement.execute();

            connection.commit();
        } catch (SQLException e) {
            throw new JdbcRepositoryException(e);
        }
    }

    @Override
    public boolean isCurrencyExists(String currencyCode) {
        try (
                var connection = source.getConnection();
                var statement = connection.prepareStatement(Query.CountByCode)
        ) {
            statement.setString(1, currencyCode);
            statement.execute();

            var cursor = statement.getResultSet();

            if (cursor.next()) {
                var total = cursor.getInt("total");
                return total > 0;
            }

        } catch (SQLException e) {
            throw new JdbcRepositoryException(e);
        }

        return false;
    }

    @Override
    public List<Exchange> fetchAll() {
        try (
                var connection = source.getConnection();
                var statement = connection.prepareStatement(Query.FetchAll)
        ) {
            statement.execute();
            var cursor = statement.getResultSet();

            List<Exchange> exchanges = new ArrayList<>();
            while (cursor.next()) {
                exchanges.add(new Exchange(
                        new Currency(
                                cursor.getString("base_code"),
                                cursor.getString("base_full_name"),
                                cursor.getString("base_sign")
                        ),
                        new Currency(
                                cursor.getString("target_code"),
                                cursor.getString("target_full_name"),
                                cursor.getString("target_sign")
                        ),
                        cursor.getBigDecimal("exchange_rate")
                ));
            }

            return exchanges;
        } catch (SQLException e) {
            throw new JdbcRepositoryException(e);
        }
    }

    private final static class Query {
        private static final String CountByCode = """
                    SELECT COUNT(1)
                    AS total
                    FROM currencies
                    WHERE code = ?
                """;
        private static final String FetchByCodes = """
                    SELECT
                        b.code AS base_code,
                        b.full_name AS base_full_name,
                        b.sign AS base_sign,
                        t.code AS target_code,
                        t.full_name AS target_full_name,
                        t.sign AS target_sign,
                        e.rate AS exchange_rate
                    FROM exchanges e
                    INNER JOIN currencies b ON e.base_currency_code = b.code
                    INNER JOIN currencies t ON e.target_currency_code = t.code
                    WHERE b.code = ? AND t.code = ?
                """;
        private static final String FetchAll = """
                    SELECT
                        b.code AS base_code,
                        b.full_name AS base_full_name,
                        b.sign AS base_sign,
                        t.code AS target_code,
                        t.full_name AS target_full_name,
                        t.sign AS target_sign,
                        e.rate AS exchange_rate
                    FROM exchanges e
                    INNER JOIN currencies b ON e.base_currency_code = b.code
                    INNER JOIN currencies t ON e.target_currency_code = t.code
                """;
        private static final String CreateExchange = """
                    INSERT INTO exchanges (base_currency_code, target_currency_code, rate)
                    VALUES (?, ?, ?)
                """;
        private static final String UpdateExchange = """
                    UPDATE exchanges
                    SET rate = ?
                    WHERE base_currency_code = ? AND target_currency_code = ?
                """;

    }
}
