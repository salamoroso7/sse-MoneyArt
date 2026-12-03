package it.unisa.c02.moneyart.gestione.filtri;

import java.io.IOException;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletResponse;

@WebFilter(filterName = "StaticResourceFilter", urlPatterns = "/static/*")
public class StaticResourceFilter implements Filter {
  private static final long CACHE_SECONDS = 7L * 24L * 60L * 60L;

  @Override
  public void init(FilterConfig filterConfig) {
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletResponse httpResponse = (HttpServletResponse) response;
    httpResponse.setHeader("Cache-Control", "public, max-age=" + CACHE_SECONDS);
    httpResponse.setHeader(
        "Expires",
        ZonedDateTime.now(ZoneOffset.UTC)
            .plusSeconds(CACHE_SECONDS)
            .format(DateTimeFormatter.RFC_1123_DATE_TIME));
    httpResponse.setHeader("X-Content-Type-Options", "nosniff");

    chain.doFilter(request, response);
  }

  @Override
  public void destroy() {
  }
}
