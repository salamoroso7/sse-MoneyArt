package it.unisa.c02.moneyart.gestione.filtri;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.zip.GZIPOutputStream;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.WriteListener;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;

@WebFilter(filterName = "CompressionFilter", urlPatterns = "/*")
public class CompressionFilter implements Filter {
  private static final int MIN_SIZE = 1024;

  @Override
  public void init(FilterConfig filterConfig) {
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest httpRequest = (HttpServletRequest) request;
    HttpServletResponse httpResponse = (HttpServletResponse) response;

    if (httpRequest.getHeader("Accept-Encoding") == null
        || !httpRequest.getHeader("Accept-Encoding").toLowerCase().contains("gzip")) {
      chain.doFilter(request, response);
      return;
    }

    BufferingResponseWrapper bufferedResponse = new BufferingResponseWrapper(httpResponse);
    chain.doFilter(request, bufferedResponse);
    bufferedResponse.finish(httpResponse);
  }

  @Override
  public void destroy() {
  }

  private static final class BufferingResponseWrapper extends HttpServletResponseWrapper {
    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private final ServletOutputStream outputStream =
        new ServletOutputStream() {
          @Override
          public boolean isReady() {
            return true;
          }

          @Override
          public void setWriteListener(WriteListener listener) {
          }

          @Override
          public void write(int value) {
            buffer.write(value);
          }
        };
    private PrintWriter writer;

    private BufferingResponseWrapper(HttpServletResponse response) {
      super(response);
    }

    @Override
    public ServletOutputStream getOutputStream() {
      return outputStream;
    }

    @Override
    public PrintWriter getWriter() {
      if (writer == null) {
        writer = new PrintWriter(outputStream);
      }
      return writer;
    }

    private void finish(HttpServletResponse originalResponse) throws IOException {
      if (writer != null) {
        writer.flush();
      }

      byte[] content = buffer.toByteArray();
      String contentType = getContentType();
      if (contentType != null) {
        originalResponse.setContentType(contentType);
      }
      for (String headerName : getHeaderNames()) {
        for (String headerValue : getHeaders(headerName)) {
          originalResponse.addHeader(headerName, headerValue);
        }
      }
      boolean compressible =
          contentType != null
              && (contentType.startsWith("text/")
                  || contentType.contains("javascript")
                  || contentType.contains("json")
                  || contentType.contains("xml")
                  || contentType.contains("svg+xml"));

      if (compressible && content.length >= MIN_SIZE && getHeader("Content-Encoding") == null) {
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(compressed)) {
          gzip.write(content);
        }
        originalResponse.setHeader("Content-Encoding", "gzip");
        originalResponse.setHeader("Vary", "Accept-Encoding");
        originalResponse.setHeader("Content-Length", Integer.toString(compressed.size()));
        originalResponse.setStatus(getStatus());
        try (OutputStream responseStream = originalResponse.getOutputStream()) {
          responseStream.write(compressed.toByteArray());
        }
      } else {
        originalResponse.setHeader("Content-Length", Integer.toString(content.length));
        originalResponse.setStatus(getStatus());
        try (OutputStream responseStream = originalResponse.getOutputStream()) {
          responseStream.write(content);
        }
      }
    }
  }
}
