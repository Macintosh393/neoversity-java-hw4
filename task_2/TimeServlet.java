package com.kosobutskyi.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.FileTemplateResolver;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@WebServlet("/time")
public class TimeServlet extends HttpServlet {
    private TemplateEngine engine;

    @Override
    public void init(ServletConfig config) throws ServletException {
        engine = new TemplateEngine();

        FileTemplateResolver resolver = new FileTemplateResolver();
        resolver.setPrefix("src/main/resources/templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML5");

        resolver.setOrder(engine.getTemplateResolvers().size());
        resolver.setCacheable(false);
        engine.addTemplateResolver(resolver);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        OffsetDateTime utcTime = OffsetDateTime.now(ZoneOffset.UTC);

        String timezone = req.getParameter("timezone");
        if (timezone == null) {
            Cookie[] cookies = req.getCookies();
            for (Cookie cookie : cookies) {
                if ("lastTimezone".equals(cookie.getName())) {
                    timezone = cookie.getValue();
                }
            }

            if (timezone == null) {
                timezone = "UTC";
            }
        } else {
            timezone = timezone.replace(" ", "+");
        }

        resp.addCookie(new Cookie("lastTimezone", timezone));

        ZoneId targetZone = ZoneId.of(timezone);
        OffsetDateTime targetTime = utcTime.atZoneSameInstant(targetZone).toOffsetDateTime();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        Context context = new Context(req.getLocale(), Map.of("time", targetTime.format(formatter) + " " + timezone));

        resp.setContentType("text/html");
        resp.setStatus(HttpServletResponse.SC_OK);
        engine.process("index", context, resp.getWriter());
        resp.getWriter().close();
    }
}
