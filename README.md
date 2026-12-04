# Product Management

Educational Java application: reads JSON files from `input/`, converts them to
`List<Product>` with Jackson, validates them, saves products through JDBC in SQLite,
then moves successful files to `output/` and failed files to `error/`.

## Requirements
- JDK 21
- Maven

## Expected JSON format

Each `.json` file must contain an array:

```json
[
  { "id": 1, "name": "Laptop", "price": 7500.0 },
  { "id": 2, "name": "Mouse", "price": 150.0 }
]
```

## Run

From the project root:

```bash
mvn clean javafx:run
```

The database file `products.db` is created automatically. Click **Process input files**
in the JavaFX window to import files.

The example uses `id`, `name` and `price`; change `Product.java` and the SQL table
if your teacher specified different product fields.
