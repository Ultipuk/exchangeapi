package xyz.ultipuk.exchangeapi.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import xyz.ultipuk.exchangeapi.ApplicationConfig;
import xyz.ultipuk.exchangeapi.repository.jdbc.exception.JdbcRepositoryException;
import xyz.ultipuk.exchangeapi.service.ExchangeService;
import xyz.ultipuk.exchangeapi.service.dto.UpdateExchangeDto;
import xyz.ultipuk.exchangeapi.service.exception.ExchangeNotFoundException;
import xyz.ultipuk.exchangeapi.servlet.error.ServletErrorMessage;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet(name = "exchange_rate", urlPatterns = "/exchangeRate/*")
public class ExchangeRateServlet extends HttpServlet {
    private final ExchangeService service = ApplicationConfig.Service.Exchange.configured();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        var currencyCodesRaw = req.getPathInfo().replaceAll("/", "");

        if (currencyCodesRaw.length() != 6) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage("Currency code format is wrong."));
            return;
        }

        var baseCurrencyCode = currencyCodesRaw.substring(0, 3);
        var targetCurrencyCode = currencyCodesRaw.substring(3, 6);

        try {
            var exchange = service.fetchByCodes(baseCurrencyCode, targetCurrencyCode);

            resp.setStatus(HttpServletResponse.SC_OK);
            mapper.writeValue(resp.getWriter(), exchange);

        } catch (JdbcRepositoryException e) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));
        }
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            var currencyCodesRaw = req.getPathInfo().replaceAll("/", "");

            if (currencyCodesRaw.length() != 6) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                mapper.writeValue(resp.getWriter(), new ServletErrorMessage("Currency code format is wrong."));
                return;
            }

            var baseCurrencyCode = currencyCodesRaw.substring(0, 3);
            var targetCurrencyCode = currencyCodesRaw.substring(3, 6);

            if (req.getParameter("rate") == null) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                mapper.writeValue(resp.getWriter(), new ServletErrorMessage("Exchange rate is not provided."));
                return;
            }

            var rate = new BigDecimal(req.getParameter("rate"));

            var exchange = service.update(new UpdateExchangeDto(baseCurrencyCode, targetCurrencyCode, rate));

            resp.setStatus(HttpServletResponse.SC_OK);
            mapper.writeValue(resp.getWriter(), exchange);

        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));

        } catch (ExchangeNotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));
        }

    }
}
