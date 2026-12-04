package com.productmanagement.model;

public class Product {
    private int id;
    private String name;
    private Double price;
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Product() { }

    public Product(int id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }


    @Override
    public String toString() {
        return "Product{id=" + id + ", name='" + name + "', price=" + price + "}";
    }
}
