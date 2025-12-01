package camerarentalapp;

import java.util.Objects;

public class Camera {

    private final int id;
    private final String brand;
    private final String model;
    private final double pricePerDay;
    private boolean rented;

    public Camera(int id, String brand, String model, double pricePerDay) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.pricePerDay = pricePerDay;
        this.rented = false;
    }

    public int getId() {
        return id;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public double getPricePerDay() {
        return pricePerDay;
    }

    public boolean isRented() {
        return rented;
    }

    public boolean isAvailable() {
        return !rented;
    }

    public void setRented(boolean rented) {
        this.rented = rented;
    }

    public String brief() {
        return brand + " " + model;
    }

    @Override
    public String toString() {
        return "Camera{" +
                "id=" + id +
                ", brand='" + brand + '\'' +
                ", model='" + model + '\'' +
                ", pricePerDay=" + pricePerDay +
                ", rented=" + rented +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Camera camera = (Camera) o;
        return id == camera.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
