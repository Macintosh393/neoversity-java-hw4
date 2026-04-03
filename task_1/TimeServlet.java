package com.kosobutskyi.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@WebServlet("/time")
public class TimeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        OffsetDateTime utcTime = OffsetDateTime.now(ZoneOffset.UTC);

        String timezone = req.getParameter("timezone");
        if (timezone == null) {
            timezone = "UTC";
        } else {
            timezone = timezone.replace(" ", "+");
        }

        ZoneId targetZone = ZoneId.of(timezone);
        OffsetDateTime targetTime = utcTime.atZoneSameInstant(targetZone).toOffsetDateTime();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().write(targetTime.format(formatter) + " " + timezone);
        resp.getWriter().close();
    }
}
