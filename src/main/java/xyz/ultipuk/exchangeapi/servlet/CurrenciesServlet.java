package xyz.ultipuk.exchangeapi.servlet;

import com.fasterxml.jackson.databind.DatabindException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import xyz.ultipuk.exchangeapi.ApplicationConfig;
import xyz.ultipuk.exchangeapi.service.CurrencyService;
import xyz.ultipuk.exchangeapi.service.dto.CreateCurrencyDto;
import xyz.ultipuk.exchangeapi.service.exception.CurrencyAlreadyExistsException;
import xyz.ultipuk.exchangeapi.servlet.error.ServletErrorMessage;

import java.io.IOException;

@WebServlet(name = "currencies", urlPatterns = "/currencies")
public class CurrenciesServlet extends HttpServlet {
    private final CurrencyService service = ApplicationConfig.Service.Currency.configured();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            var currencies = service.fetchAll();
            resp.setStatus(HttpServletResponse.SC_OK);
            mapper.writeValue(resp.getWriter(), currencies);

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            var payload = mapper.readValue(req.getReader(), CreateCurrencyDto.class);
            var currencyDto = service.createCurrency(payload);

            resp.setStatus(HttpServletResponse.SC_CREATED);
            mapper.writeValue(resp.getWriter(), currencyDto);

        } catch (DatabindException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));

        } catch (CurrencyAlreadyExistsException e) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));
        }
    }
}
