package xyz.ultipuk.exchangeapi.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import xyz.ultipuk.exchangeapi.ApplicationConfig;
import xyz.ultipuk.exchangeapi.service.ConvertService;
import xyz.ultipuk.exchangeapi.service.dto.ConvertDto;
import xyz.ultipuk.exchangeapi.servlet.error.ServletErrorMessage;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet(name = "exchange", urlPatterns = "/exchange")
public class ExchangeServlet extends HttpServlet {
    private final ConvertService service = ApplicationConfig.Service.Convert.configured();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            var baseCurrencyCode = req.getParameter("from");
            var targetCurrencyCode = req.getParameter("to");
            var amount = new BigDecimal(req.getParameter("amount"));

            var result = service.convert(new ConvertDto(baseCurrencyCode, targetCurrencyCode, amount));

            resp.setStatus(HttpServletResponse.SC_OK);
            mapper.writeValue(resp.getWriter(), result);

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(resp.getWriter(), new ServletErrorMessage(e.getMessage()));
        }
    }
}
