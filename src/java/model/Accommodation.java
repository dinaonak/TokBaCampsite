package model;

import java.io.Serializable;

/**
 * Campsite plot or hall accommodation entity.
 */
public class Accommodation implements Serializable {
    private static final long serialVersionUID = 1L;

    private int accommodationID;
    private String name;
    private String type;
    private double mapXPosition;
    private double mapYPosition;
    private int maxCapacity;
    private double pricePerNight;
    private String plotSize;
    private String imageAttachment;
    private String status = "Active";
    private boolean booked;

    public Accommodation() {
    }

    public Accommodation(int accommodationID, String name, String type, double mapXPosition, double mapYPosition, int maxCapacity, double pricePerNight, String status) {
        this.accommodationID = accommodationID;
        this.name = name;
        this.type = type;
        this.mapXPosition = mapXPosition;
        this.mapYPosition = mapYPosition;
        this.maxCapacity = maxCapacity;
        this.pricePerNight = pricePerNight;
        this.status = status;
        this.plotSize = defaultSizeForType(type);
    }

    public static String defaultSizeForType(String type) {
        return "Hall".equalsIgnoreCase(type) ? "40 ft \u00d7 60 ft (223.0 m\u00b2)" : "20 ft \u00d7 20 ft (37.2 m\u00b2)";
    }

    public int getAccommodationID() {
        return accommodationID;
    }

    public void setAccommodationID(int id) {
        this.accommodationID = id;
    }

    /** JSP EL alias */
    public int getId() {
        return accommodationID;
    }

    public void setId(int id) {
        this.accommodationID = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String n) {
        this.name = n;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getMapXPosition() {
        return mapXPosition;
    }

    public void setMapXPosition(double mapXPosition) {
        this.mapXPosition = mapXPosition;
    }

    public double getMapYPosition() {
        return mapYPosition;
    }

    public void setMapYPosition(double mapYPosition) {
        this.mapYPosition = mapYPosition;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    /** JSP EL alias */
    public int getCapacity() {
        return maxCapacity;
    }

    public void setCapacity(int capacity) {
        this.maxCapacity = capacity;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(double p) {
        this.pricePerNight = p;
    }

    /** JSP EL alias */
    public double getPrice() {
        return pricePerNight;
    }

    public void setPrice(double p) {
        this.pricePerNight = p;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPlotSize() {
        if (plotSize != null && !plotSize.trim().isEmpty()) {
            return plotSize;
        }
        return defaultSizeForType(type);
    }

    public void setPlotSize(String plotSize) {
        this.plotSize = plotSize;
    }

    /** JSP EL alias */
    public String getSize() {
        return getPlotSize();
    }

    public String getImageAttachment() {
        return imageAttachment;
    }

    public void setImageAttachment(String imageAttachment) {
        this.imageAttachment = imageAttachment;
    }

    /** Relative path for the plot/hall illustration image (uploaded attachment or category default). */
    public String getIllustrationPath() {
        if (imageAttachment != null && !imageAttachment.trim().isEmpty()) {
            return "uploads/" + imageAttachment;
        }
        return "Hall".equalsIgnoreCase(type) ? "images/hall-illustration.svg" : "images/plot-illustration.svg";
    }

    public boolean isBooked() {
        return booked;
    }

    public void setBooked(boolean booked) {
        this.booked = booked;
    }
}
