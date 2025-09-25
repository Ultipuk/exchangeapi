package xyz.ultipuk.exchangeapi.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import xyz.ultipuk.exchangeapi.ApplicationConfig;
import xyz.ultipuk.exchangeapi.service.ExchangeService;
import xyz.ultipuk.exchangeapi.service.dto.CreateExchangeDto;
import xyz.ultipuk.exchangeapi.service.exception.CurrencyNotFoundException;
import xyz.ultipuk.exchangeapi.service.exception.ExchangeAlreadyExistsException;
import xyz.ultipuk.exchangeapi.servlet.error.ServletErrorMessage;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet(name = "exchange_rates", urlPatterns = "/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {
    private final ExchangeService service = ApplicationConfig.Service.Exchange.configured();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            var exchangeRates = service.fetchAll();
            resp.setStatus(HttpServletResponse.SC_OK);
            mapper.writeValue(resp.getWriter(), exchangeRates);

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            var baseCurrencyCode = req.getParameter("baseCurrencyCode");
            var targetCurrencyCode = req.getParameter("targetCurrencyCode");
            var rate = new BigDecimal(req.getParameter("rate"));

            var exchangeDto = service.create(new CreateExchangeDto(
                    baseCurrencyCode,
                    targetCurrencyCode,
                    rate
            ));

            resp.setStatus(HttpServletResponse.SC_CREATED);
            mapper.writeValue(resp.getWriter(), exchangeDto);

        } catch (IllegalStateException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));

        } catch (ExchangeAlreadyExistsException e) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));

        } catch (CurrencyNotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));
        }
    }
}
