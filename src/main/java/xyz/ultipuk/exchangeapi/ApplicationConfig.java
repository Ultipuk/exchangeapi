package xyz.ultipuk.exchangeapi;

import org.postgresql.ds.PGSimpleDataSource;
import xyz.ultipuk.exchangeapi.repository.CurrencyRepository;
import xyz.ultipuk.exchangeapi.repository.ExchangeRepository;
import xyz.ultipuk.exchangeapi.repository.jdbc.JdbcCurrencyRepository;
import xyz.ultipuk.exchangeapi.repository.jdbc.JdbcExchangeRepository;
import xyz.ultipuk.exchangeapi.service.ConvertService;
import xyz.ultipuk.exchangeapi.service.CurrencyService;
import xyz.ultipuk.exchangeapi.service.ExchangeService;
import xyz.ultipuk.exchangeapi.service.impl.BaseConvertService;
import xyz.ultipuk.exchangeapi.service.impl.BaseCurrencyService;
import xyz.ultipuk.exchangeapi.service.impl.BaseExchangeService;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.Properties;

public interface ApplicationConfig {
    interface Connections {

        final class Postgres {
            private static final PGSimpleDataSource source = new PGSimpleDataSource();

            static {
                String url = System.getenv("DB_URL");
                String username = System.getenv("DB_USERNAME");
                String password = System.getenv("DB_PASSWORD");

                if (url == null || username == null || password == null) {
                    try (var stream = Postgres.class.getResourceAsStream("/postgres.properties")) {
                        var properties = new Properties();

                        properties.load(stream);
                        url = properties.getProperty("postgres.url");
                        username = properties.getProperty("postgres.username");
                        password = properties.getProperty("postgres.password");
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }

                source.setURL(url);
                source.setUser(username);
                source.setPassword(password);
            }

            public Postgres() {
            }

            public static DataSource source() {
                return source;
            }
        }
    }

    interface Service {
        final class Currency {
            public static CurrencyService configured() {
                return new BaseCurrencyService(Repository.Currency.configured());
            }
        }

        final class Exchange {
            public static ExchangeService configured() {
                return new BaseExchangeService(Repository.Exchange.configured());
            }
        }

        final class Convert {
            public static ConvertService configured() {
                return new BaseConvertService(Repository.Exchange.configured());
            }
        }
    }

    interface Repository {
        final class Currency {
            public static CurrencyRepository configured() {
                return new JdbcCurrencyRepository(Connections.Postgres.source());
            }
        }

        final class Exchange {
            public static ExchangeRepository configured() {
                return new JdbcExchangeRepository(Connections.Postgres.source());
            }
        }
    }
}
