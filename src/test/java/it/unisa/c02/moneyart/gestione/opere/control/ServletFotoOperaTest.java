package it.unisa.c02.moneyart.gestione.opere.control;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class ServletFotoOperaTest {

  @Test
  void resizePngReducesImageWhilePreservingAspectRatio() throws IOException {
    BufferedImage image = new BufferedImage(800, 400, BufferedImage.TYPE_INT_ARGB);
    ByteArrayOutputStream original = new ByteArrayOutputStream();
    ImageIO.write(image, "png", original);

    byte[] resizedBytes = ServletFotoOpera.resizePng(original.toByteArray());
    BufferedImage resized = ImageIO.read(new ByteArrayInputStream(resizedBytes));

    assertEquals(396, resized.getWidth());
    assertEquals(198, resized.getHeight());
  }

  @Test
  void resizePngDoesNotUpscaleSmallImages() throws IOException {
    BufferedImage image = new BufferedImage(200, 100, BufferedImage.TYPE_INT_ARGB);
    ByteArrayOutputStream original = new ByteArrayOutputStream();
    ImageIO.write(image, "png", original);
    byte[] originalBytes = original.toByteArray();

    assertArrayEquals(originalBytes, ServletFotoOpera.resizePng(originalBytes));
  }

  @Test
  void resizePngSupportsCardWidth() throws IOException {
    BufferedImage image = new BufferedImage(640, 320, BufferedImage.TYPE_INT_ARGB);
    ByteArrayOutputStream original = new ByteArrayOutputStream();
    ImageIO.write(image, "png", original);

    BufferedImage resized =
        ImageIO.read(new ByteArrayInputStream(ServletFotoOpera.resizePng(original.toByteArray(), 320)));

    assertEquals(320, resized.getWidth());
    assertEquals(160, resized.getHeight());
  }

  @Test
  void resizePngSupportsExploreCardWidth() throws IOException {
    BufferedImage image = new BufferedImage(640, 320, BufferedImage.TYPE_INT_ARGB);
    ByteArrayOutputStream original = new ByteArrayOutputStream();
    ImageIO.write(image, "png", original);

    BufferedImage resized = ImageIO.read(new ByteArrayInputStream(
        ServletFotoOpera.resizePng(original.toByteArray(), 360)));

    assertEquals(360, resized.getWidth());
    assertEquals(180, resized.getHeight());
  }

  @Test
  void resizePngSupportsStandardCardWidth() throws IOException {
    BufferedImage image = new BufferedImage(680, 340, BufferedImage.TYPE_INT_ARGB);
    ByteArrayOutputStream original = new ByteArrayOutputStream();
    ImageIO.write(image, "png", original);

    BufferedImage resized = ImageIO.read(new ByteArrayInputStream(
        ServletFotoOpera.resizePng(original.toByteArray(), 340)));

    assertEquals(340, resized.getWidth());
    assertEquals(170, resized.getHeight());
  }
}
