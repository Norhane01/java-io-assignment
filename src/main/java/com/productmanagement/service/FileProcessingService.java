package com.productmanagement.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.productmanagement.exception.MalFormedFileException;
import com.productmanagement.model.Product;
import com.productmanagement.repository.ProductRepository;

import java.io.IOException;
import java.nio.file.*;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Stream;

public class FileProcessingService {
    private final Path input;
    private final Path output;
    private final Path error;
    private final ObjectMapper mapper = new ObjectMapper();
    private final ProductRepository repository;

    public FileProcessingService(ProductRepository repository) {
        this(repository, Path.of("input"), Path.of("output"), Path.of("error"));
    }

    public FileProcessingService(ProductRepository repository,
                                 Path input, Path output, Path error) {
        this.repository = repository;
        this.input = input;
        this.output = output;
        this.error = error;
    }

    public ProcessingResult processInputFiles() throws IOException {
        Files.createDirectories(input);
        Files.createDirectories(output);
        Files.createDirectories(error);

        int success = 0;
        int failed = 0;

        try (Stream<Path> stream = Files.list(input)) {
            List<Path> files = stream.filter(Files::isRegularFile).toList();

            for (Path file : files) {
                Path destination = output;
                try {
                    repository.saveAll(parseFile(file));
                } catch (MalFormedFileException | SQLException e) {
                    System.err.println("File " + file.getFileName() + ": " + e.getMessage());
                    destination = error;
                }

                try {
                    moveFile(file, destination);
                } catch (IOException e) {
                    System.err.println("Move failed for " + file.getFileName() + ": " + e.getMessage());
                    destination = error; // counted as failed, file stays in input
                }

                if (destination.equals(output)) success++;
                else failed++;
            }
        }
        return new ProcessingResult(success, failed);
    }

    private List<Product> parseFile(Path file) throws MalFormedFileException {
        if (!file.getFileName().toString().toLowerCase().endsWith(".json")) {
            throw new MalFormedFileException("The file must have a .json extension.");
        }

        try {
            List<Product> products = mapper.readValue(
                    file.toFile(), new TypeReference<List<Product>>() {});

            if (products == null || products.isEmpty()) {
                throw new MalFormedFileException("The JSON file contains no products.");
            }

            for (Product p : products) {
                if (p == null || p.getId() <= 0 || p.getName() == null
                        || p.getName().isBlank()
                        || p.getPrice() == null || p.getPrice() < 0
                        || !Double.isFinite(p.getPrice())) {
                    throw new MalFormedFileException("A product contains invalid data.");
                }
            }
            return products;
        } catch (MalFormedFileException e) {
            throw e;
        } catch (Exception e) {
            throw new MalFormedFileException(
                    "The JSON content cannot be converted into Product objects.", e);
        }
    }

    private void moveFile(Path file, Path destination) throws IOException {
        Files.move(file, destination.resolve(file.getFileName()),
                StandardCopyOption.REPLACE_EXISTING);
    }

    public record ProcessingResult(int successfulFiles, int failedFiles) { }
}