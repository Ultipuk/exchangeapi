package xyz.ultipuk.exchangeapi.repository.jdbc;

import xyz.ultipuk.exchangeapi.repository.CurrencyRepository;
import xyz.ultipuk.exchangeapi.repository.jdbc.exception.JdbcRepositoryException;
import xyz.ultipuk.exchangeapi.repository.model.Currency;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcCurrencyRepository implements CurrencyRepository {
    private final DataSource source;

    public JdbcCurrencyRepository(DataSource source) {
        this.source = source;
    }

    @Override
    public void create(Currency currency) {
        try (
                var connection = source.getConnection();
                var statement = connection.prepareStatement(Query.queryAddCurrency)
        ) {
            connection.setAutoCommit(false);

            statement.setString(1, currency.code());
            statement.setString(2, currency.fullName());
            statement.setString(3, currency.sign());

            statement.execute();

            connection.commit();
            ;

        } catch (SQLException e) {
            throw new JdbcRepositoryException(e);
        }
    }

    @Override
    public List<Currency> fetchAll() {
        try (
                var connection = source.getConnection();
                var statement = connection.prepareStatement(Query.queryFetchAll)
        ) {
            statement.execute();
            var cursor = statement.getResultSet();

            List<Currency> currencies = new ArrayList<>();
            while (cursor.next()) {
                currencies.add(new Currency(
                        cursor.getString("code"),
                        cursor.getString("full_name"),
                        cursor.getString("sign")
                ));
            }

            return currencies;

        } catch (SQLException e) {
            throw new JdbcRepositoryException(e);
        }
    }

    @Override
    public Optional<Currency> fetchByCode(String code) {
        try (
                var connection = source.getConnection();
                var statement = connection.prepareStatement(Query.queryFetchByCode)
        ) {
            statement.setString(1, code);
            statement.execute();

            var cursor = statement.getResultSet();

            if (cursor.next()) {
                return Optional.of(new Currency(
                        cursor.getString("code"),
                        cursor.getString("full_name"),
                        cursor.getString("sign")
                ));
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new JdbcRepositoryException(e);
        }
    }

    private final static class Query {
        private static final String queryAddCurrency = """
                    INSERT INTO currencies (code, full_name, sign)
                    VALUES (?, ?, ?);
                """;
        private static final String queryFetchAll = """
                    SELECT code, full_name, sign
                    FROM currencies
                """;
        private static final String queryFetchByCode = """
                    SELECT code, full_name, sign
                    FROM currencies
                    WHERE code = ?
                """;

    }
}
