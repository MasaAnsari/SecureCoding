package finalcodes;

class Shipment {

    private static int idCounter = 1000;

    private String trackingId;
    private String description;
    private String customerUsername;
    private String assignedDriverUsername;

    private DeliveryStatus status;

    public Shipment(final String description, final String customerUsername) {

        this.trackingId = "SHIP" + +idCounter;

        this.description = description;
        this.customerUsername = customerUsername;

        this.assignedDriverUsername = null;

        this.status = DeliveryStatus.PENDING;
    }

    public Shipment(String trackingId,
            String description,
            String customerUsername,
            String assignedDriverUsername,
            DeliveryStatus status) {

        this.trackingId = trackingId;
        this.description = description;
        this.customerUsername = customerUsername;
        this.assignedDriverUsername = assignedDriverUsername;
        this.status = status;

        updateCounter(trackingId);
    }

    private static void updateCounter(String trackingId) {

        try {

            int number = Integer.parseInt(
                    trackingId.replace("SHIP", ""));

            if (number > idCounter) {
                idCounter = number;
            }

        } catch (Exception e) {
            System.out.println("Operation failed.");
        }
    }

    public String getTrackingId() {
        return trackingId;
    }

    public String getDescription() {
        return description;
    }

    public String getCustomerUsername() {
        return customerUsername;
    }

    public String getAssignedDriverUsername() {
        return assignedDriverUsername;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public void setAssignedDriverUsername(String assignedDriverUsername) {
        this.assignedDriverUsername = assignedDriverUsername;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }
}