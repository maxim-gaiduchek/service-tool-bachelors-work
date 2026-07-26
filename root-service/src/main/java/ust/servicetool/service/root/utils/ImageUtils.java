package ust.servicetool.service.root.utils;

import ust.servicetool.service.root.domain.Sizable;
import lombok.experimental.UtilityClass;
import org.imgscalr.Scalr;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@UtilityClass
public class ImageUtils {

    public <S extends Sizable> Map<S, BufferedImage> resizeImages(InputStream input, S[] sizes) throws IOException {
        var originalImage = ImageIO.read(input);
        var result = Arrays.stream(sizes)
                .filter(s -> !s.isSizable())
                .collect(Collectors.toMap(Function.identity(), s -> originalImage));
        var resizableSizes = Arrays.stream(sizes)
                .filter(Sizable::isSizable)
                // .sorted(Comparator.comparingInt((S s) -> s.getWidth() * s.getHeight()).reversed())
                .toList();
        for (S size : resizableSizes) {
            var resizedImage = resizeImage(originalImage, size);
            result.put(size, resizedImage);
        }
        return result;
    }

    public <S extends Sizable> BufferedImage resizeImage(BufferedImage originalImage, S targetSize) {
        if (!targetSize.isSizable()) {
            return originalImage;
        }
        return resizeImage(originalImage, targetSize.getWidth(), targetSize.getHeight());
    }

    public BufferedImage resizeImage(BufferedImage originalImage, int targetWidth, int targetHeight) {
        return Scalr.resize(originalImage, targetWidth, targetHeight);
    }

    public byte[] toByteArray(BufferedImage bi, String format) throws IOException {
        var baos = new ByteArrayOutputStream();
        ImageIO.write(bi, format, baos);
        return baos.toByteArray();
    }

    public InputStream toInputStream(BufferedImage image, String format) throws IOException {
        return new ByteArrayInputStream(toByteArray(image, format));
    }
}
