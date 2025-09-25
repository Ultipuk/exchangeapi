package xyz.ultipuk.exchangeapi.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import xyz.ultipuk.exchangeapi.ApplicationConfig;
import xyz.ultipuk.exchangeapi.service.CurrencyService;
import xyz.ultipuk.exchangeapi.service.exception.CurrencyNotFoundException;
import xyz.ultipuk.exchangeapi.servlet.error.ServletErrorMessage;

import java.io.IOException;

@WebServlet(name = "currency", urlPatterns = "/currency/*")
public class CurrencyServlet extends HttpServlet {
    private final CurrencyService service = ApplicationConfig.Service.Currency.configured();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            var currencyCode = req.getPathInfo().replaceAll("/", "");

            if (currencyCode.isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                mapper.writeValue(resp.getWriter(), new ServletErrorMessage("Currency code is not provided."));
                return;
            }

            var currency = service.fetchByCode(currencyCode);

            resp.setStatus(HttpServletResponse.SC_OK);
            mapper.writeValue(resp.getWriter(), currency);

        } catch (CurrencyNotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));
        }
    }
}
