package com.productmanagement.ui;

import com.productmanagement.model.Product;
import com.productmanagement.repository.ProductRepository;
import com.productmanagement.service.FileProcessingService;
import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Dashboard extends Application {
    private Label status;
    private Label productCount;
    private ProductRepository repository;
    private final TableView<Product> table = new TableView<>();

    @Override
    public void start(Stage stage) {
        status = new Label("Ready. Add JSON files to the input folder.");
        productCount = new Label();

        Label title = new Label("Product Management Dashboard");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TableColumn<Product, Number> id = new TableColumn<>("ID");
        id.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        TableColumn<Product, String> name = new TableColumn<>("Name");
        name.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getName()));
        TableColumn<Product, Number> price = new TableColumn<>("Price");
        price.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getPrice()));
        table.getColumns().add(id);
        table.getColumns().add(name);
        table.getColumns().add(price);

        try {
            repository = new ProductRepository();
            refresh();
        } catch (Exception e) {
            status.setText("Database error: " + e.getMessage());
        }

        Button processButton = new Button("Process input files");
        processButton.setOnAction(event -> processFiles());

        VBox root = new VBox(15, title, productCount, table, processButton, status);
        root.setPadding(new Insets(25));
        stage.setTitle("Product Management");
        stage.setScene(new Scene(root, 600, 500));
        stage.show();
    }

    private void processFiles() {
        if (repository == null) {
            status.setText("Database is not available.");
            return;
        }
        try {
            FileProcessingService service = new FileProcessingService(repository);
            FileProcessingService.ProcessingResult result = service.processInputFiles();
            status.setText("Processed: " + result.successfulFiles()
                    + " | Failed: " + result.failedFiles());
            refresh();
        } catch (Exception e) {
            status.setText("Processing error: " + e.getMessage());
        }
    }

    private void refresh() throws Exception {
        productCount.setText("Products stored in database: " + repository.countProducts());
        table.getItems().setAll(repository.findAll());
    }
}