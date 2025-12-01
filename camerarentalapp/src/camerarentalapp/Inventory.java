package camerarentalapp;

import java.util.*;
import java.util.stream.Collectors;

public class Inventory {

    private final Map<Integer, Camera> cameras = new HashMap<>();
    private int nextId = 1;

    public Camera addCamera(String brand, String model, double pricePerDay) {
        Camera cam = new Camera(nextId++, brand, model, pricePerDay);
        cameras.put(cam.getId(), cam);
        return cam;
    }

    public Camera removeCamera(int id) {
        return cameras.remove(id);
    }

    public Camera getCamera(int id) {
        return cameras.get(id);
    }

    public List<Camera> listAllCameras() {
        return cameras.values().stream()
                .sorted(Comparator.comparingInt(Camera::getId))
                .collect(Collectors.toList());
    }

    public List<Camera> listAvailableCameras() {
        return cameras.values().stream()
                .filter(Camera::isAvailable)
                .sorted(Comparator.comparingInt(Camera::getId))
                .collect(Collectors.toList());
    }

    public void addSeed(String brand, String model, double pricePerDay) {
        addCamera(brand, model, pricePerDay);
    }

    public boolean isEmpty() {
        return cameras.isEmpty();
    }
}
