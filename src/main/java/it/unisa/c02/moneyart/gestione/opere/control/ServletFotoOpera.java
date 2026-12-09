package it.unisa.c02.moneyart.gestione.opere.control;

import it.unisa.c02.moneyart.gestione.opere.service.OperaService;
import it.unisa.c02.moneyart.model.beans.Opera;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Blob;
import java.sql.SQLException;
import java.util.HexFormat;
import javax.imageio.ImageIO;
import javax.inject.Inject;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Questa servlet gestisce il caricamento di un'immagine.
 *
 */
@WebServlet(name = "ServletFotoOpera", value = "/artworkPicture")
public class ServletFotoOpera extends HttpServlet {
  private static final int EXPLORE_IMAGE_WIDTH = 396;
  private static final int EXPLORE_CARD_IMAGE_WIDTH = 360;
  private static final int STANDARD_CARD_IMAGE_WIDTH = 340;
  private static final int CARD_IMAGE_WIDTH = 320;
  private static final int CACHE_SECONDS = 604800;


  @Override
  protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
      throws ServletException, IOException {

    final String idParameter = request.getParameter("id");
    int idOpera;
    try {
      idOpera = Integer.parseInt(idParameter);
    } catch (final NumberFormatException | NullPointerException e) {
      response.sendError(HttpServletResponse.SC_BAD_REQUEST, "identificativo opera non valido");
      return;
    }

    final Opera opera = operaService.getArtwork(idOpera);
    if (opera == null) {
      response.sendError(HttpServletResponse.SC_BAD_REQUEST, "opera non trovato");
      return;
    }
    final Blob imgBlob = opera.getImmagine();
    if (imgBlob == null) {
      response.sendError(HttpServletResponse.SC_NOT_FOUND, "immagine opera non disponibile");
      return;
    }
    byte[] imageBytes;
    try {
      imageBytes = imgBlob.getBytes(1, (int) imgBlob.length());
    } catch (final SQLException e) {
      response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
          "errore durante il processamento dell'immagine");
      return;
    }
    if (request.getParameter("width") != null) {
      int requestedWidth;
      try {
        requestedWidth = Integer.parseInt(request.getParameter("width"));
      } catch (NumberFormatException e) {
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "larghezza immagine non valida");
        return;
      }
      if (requestedWidth != EXPLORE_IMAGE_WIDTH
          && requestedWidth != EXPLORE_CARD_IMAGE_WIDTH
          && requestedWidth != STANDARD_CARD_IMAGE_WIDTH
          && requestedWidth != CARD_IMAGE_WIDTH) {
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "larghezza immagine non valida");
        return;
      }
      try {
        imageBytes = resizePng(imageBytes, requestedWidth);
      } catch (IOException e) {
        response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
            "errore durante il ridimensionamento dell'immagine");
        return;
      }
    }
    final String etag = createEtag(imageBytes);
    response.setHeader("Cache-Control", "public, max-age=" + CACHE_SECONDS);
    response.setHeader("ETag", "\"" + etag + "\"");
    final String ifNoneMatch = request.getHeader("If-None-Match");
    if (etag.equals(ifNoneMatch) || ("\"" + etag + "\"").equals(ifNoneMatch)) {
      response.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
      return;
    }
    response.setContentType("image/png");
    response.setContentLength(imageBytes.length);
    response.getOutputStream().write(imageBytes);
  }

  private String createEtag(final byte[] imageBytes) {
    try {
      final MessageDigest digest = MessageDigest.getInstance("SHA-256");
      return HexFormat.of().formatHex(digest.digest(imageBytes));
    } catch (final NoSuchAlgorithmException e) {
      return Integer.toHexString(java.util.Arrays.hashCode(imageBytes));
    }
  }

  static byte[] resizePng(byte[] imageBytes) throws IOException {
    return resizePng(imageBytes, EXPLORE_IMAGE_WIDTH);
  }

  static byte[] resizePng(byte[] imageBytes, int targetWidth) throws IOException {
    BufferedImage source = ImageIO.read(new ByteArrayInputStream(imageBytes));
    if (source == null) {
      throw new IOException("Formato immagine non supportato");
    }
    int largestDimension = Math.max(source.getWidth(), source.getHeight());
    if (largestDimension <= targetWidth) {
      return imageBytes;
    }

    double scale = (double) targetWidth / largestDimension;
    int width = Math.max(1, (int) Math.round(source.getWidth() * scale));
    int height = Math.max(1, (int) Math.round(source.getHeight() * scale));
    BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = resized.createGraphics();
    graphics.setRenderingHint(
        RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    graphics.setRenderingHint(
        RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    graphics.drawImage(source, 0, 0, width, height, null);
    graphics.dispose();

    ByteArrayOutputStream output = new ByteArrayOutputStream();
    if (!ImageIO.write(resized, "png", output)) {
      throw new IOException("Impossibile codificare l'immagine ridimensionata");
    }
    return output.toByteArray();
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED,
        "Metodo POST non consentito per le immagini");
  }

  @Inject
  private OperaService operaService;
}
