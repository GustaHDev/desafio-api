package com.gft.desafio_api.DTOs;

import jakarta.validation.constraints.Positive;

public class ProductRequest {
    
    @Positive
    private double weight;          

    @Positive
    private double height;          

    @Positive
    private double width;           

    @Positive
    private double length;          
    
    public ProductRequest(double weight, double height, double width, double length) {
        this.weight = weight;
        this.height = height;
        this.width = width;
        this.length = length;
    }

    
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }

    public double getWidth() { return width; }
    public void setWidth(double width) { this.width = width; }

    public double getLength() { return length; }
    public void setLength(double length) { this.length = length; }
}
