package com.productmanagement.service;

import com.productmanagement.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

class FileProcessingServiceTest {

    @TempDir
    Path tmp;

    private ProductRepository repository;
    private FileProcessingService service;
    private Path input, output, error;

    @BeforeEach
    void setUp() throws IOException {
        repository = mock(ProductRepository.class);
        input = tmp.resolve("input");
        output = tmp.resolve("output");
        error = tmp.resolve("error");
        Files.createDirectories(input);
        service = new FileProcessingService(repository, input, output, error);
    }

    @Test
    void validJson_isSavedAndMovedToOutput() throws Exception {
        Files.writeString(input.resolve("ok.json"),
                "[{\"id\":1,\"name\":\"Laptop\",\"price\":999.99}]");

        var result = service.processInputFiles();

        assertEquals(1, result.successfulFiles());
        assertEquals(0, result.failedFiles());
        assertTrue(Files.exists(output.resolve("ok.json")));
        verify(repository).saveAll(anyList());
    }

    @Test
    void nonJsonExtension_isMovedToError() throws Exception {
        Files.writeString(input.resolve("notes.txt"), "hello");

        var result = service.processInputFiles();

        assertEquals(1, result.failedFiles());
        assertTrue(Files.exists(error.resolve("notes.txt")));
        verify(repository, never()).saveAll(anyList());
    }

    @Test
    void invalidProductData_isMovedToError() throws Exception {
        Files.writeString(input.resolve("bad.json"),
                "[{\"id\":-1,\"name\":\"\",\"price\":5}]");

        var result = service.processInputFiles();

        assertEquals(1, result.failedFiles());
        assertTrue(Files.exists(error.resolve("bad.json")));
    }

    @Test
    void brokenJson_isMovedToError() throws Exception {
        Files.writeString(input.resolve("broken.json"), "{ pas du json");

        var result = service.processInputFiles();

        assertEquals(1, result.failedFiles());
        assertTrue(Files.exists(error.resolve("broken.json")));
    }

    @Test
    void emptyArray_isMovedToError() throws Exception {
        Files.writeString(input.resolve("empty.json"), "[]");

        var result = service.processInputFiles();

        assertEquals(1, result.failedFiles());
    }
}