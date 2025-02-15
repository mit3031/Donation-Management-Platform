package com.ufund.Models;

public class Need {
    public String Name;
    public int Quantity;
    public double Price;
    public int Status;
    public String Category;

    public Need(){}

    public Need(String Name, int Quantity, double Price, int Status, String category) {
        this.Name = Name;
        this.Quantity = Quantity;
        this.Price = Price;
        this.Status = Status;
        this.Category = category;
    };

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public int getQuantity() {
        return Quantity;
    }

    public void setQuantity(int quantity) {
        Quantity = quantity;
    }

    public double getPrice() {
        return Price;
    }

    public void setPrice(double Price) {
        this.Price = Price;
    }

    public int getStatus() {
        return Status;
    }

    public void setStatus(int Status) {
        this.Status = Status;
    }

    public String getCategory() {
        return Category;
    }

    public void setCategory(String category) {
        Category = category;
    }

    @Override
    public String toString() {
        return "Need{" +
                "Name='" + Name + '\'' +
                ", Quantity=" + Quantity +
                ", Price=" + Price +
                ", Status=" + Status +
                ", Category='" + Category + '\'' +
                '}';
    }
    
}
