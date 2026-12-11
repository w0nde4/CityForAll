package com.example.accessmap.photo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ImageTypeTest {

    @Test
    void detectsJpeg() {
        byte[] data = new byte[16];
        data[0] = (byte) 0xFF;
        data[1] = (byte) 0xD8;
        data[2] = (byte) 0xFF;
        assertEquals(ImageType.JPEG, ImageType.detect(data));
    }

    @Test
    void detectsPng() {
        byte[] data = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
        assertEquals(ImageType.PNG, ImageType.detect(data));
    }

    @Test
    void detectsWebp() {
        byte[] data = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'};
        assertEquals(ImageType.WEBP, ImageType.detect(data));
    }

    @Test
    void rejectsUnknownSignature() {
        byte[] data = "not an image".getBytes();
        assertNull(ImageType.detect(data));
    }
}
