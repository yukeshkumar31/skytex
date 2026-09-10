package com.skytex.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ClothImageServiceTest {

    @Test
    void detectImageKind_recognizesCommonFormats() {
        byte[] jpeg = new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        byte[] png = new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00, 0x00, 0x00};
        byte[] gif = new byte[] {'G', 'I', 'F', '8', '9', 'a', 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        byte[] webp = new byte[] {'R', 'I', 'F', 'F', 0x00, 0x00, 0x00, 0x00, 'W', 'E', 'B', 'P'};
        byte[] svg = "<svg xmlns='http://www.w3.org/2000/svg'></svg>".getBytes();

        assertEquals("jpeg", ClothImageService.detectImageKind(jpeg));
        assertEquals("png", ClothImageService.detectImageKind(png));
        assertEquals("gif", ClothImageService.detectImageKind(gif));
        assertEquals("webp", ClothImageService.detectImageKind(webp));
        assertNull(ClothImageService.detectImageKind(svg));
        assertNull(ClothImageService.detectImageKind(new byte[] {1, 2, 3}));
    }
}
