package dao;

import model.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe singleton repository backing all DataAccess classes with initial Tok'Ba Campsite seed data
 * and automatic disk snapshot persistence.
 */
public class DataStore implements Serializable {
    private static final long serialVersionUID = 2L;
    private static final File STORE_FILE = new File(System.getProperty("java.io.tmpdir"), "tokba_campsite_store_v2.ser");
    private static DataStore instance;

    public final AtomicInteger userSeq = new AtomicInteger(100);
    public final AtomicInteger accSeq = new AtomicInteger(25);
    public final AtomicInteger utilSeq = new AtomicInteger(10);
    public final AtomicInteger resSeq = new AtomicInteger(1005);
    public final AtomicInteger paySeq = new AtomicInteger(500);
    public final AtomicInteger annSeq = new AtomicInteger(10);                                                    
    public final AtomicInteger maintSeq = new AtomicInteger(10);
    public final AtomicInteger inqSeq = new AtomicInteger(100);
    public final AtomicInteger respSeq = new AtomicInteger(200);
    public final AtomicInteger faqSeq = new AtomicInteger(10);
    public final AtomicInteger revSeq = new AtomicInteger(10);
    public final AtomicInteger compSeq = new AtomicInteger(10);
    public final AtomicInteger photoSeq = new AtomicInteger(10);

    public final Map<Integer, User> users = new LinkedHashMap<Integer, User>();
    public final Map<Integer, Accommodation> accommodations = new LinkedHashMap<Integer, Accommodation>();
    public final Map<Integer, Utility> utilities = new LinkedHashMap<Integer, Utility>();
    public final Map<Integer, Reservation> reservations = new LinkedHashMap<Integer, Reservation>();
    public final Map<Integer, Payment> payments = new LinkedHashMap<Integer, Payment>();
    public final Map<Integer, Announcement> announcements = new LinkedHashMap<Integer, Announcement>();
    public final Map<Integer, MaintenanceTask> maintenanceTasks = new LinkedHashMap<Integer, MaintenanceTask>();
    public final Map<Integer, Inquiry> inquiries = new LinkedHashMap<Integer, Inquiry>();
    public final Map<Integer, FAQ> faqs = new LinkedHashMap<Integer, FAQ>();
    public final Map<Integer, Review> reviews = new LinkedHashMap<Integer, Review>();
    public final Map<Integer, Complaint> complaints = new LinkedHashMap<Integer, Complaint>();
    public final Map<Integer, PhotoEvidence> photoEvidences = new LinkedHashMap<Integer, PhotoEvidence>();

    private DataStore() {
        seed();
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            if (STORE_FILE.exists()) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(STORE_FILE))) {
                    Object obj = ois.readObject();
                    if (obj instanceof DataStore) {
                        instance = (DataStore) obj;
                    }
                } catch (Exception ignored) {
                    instance = null;
                }
            }
            if (instance == null) {
                instance = new DataStore();
                saveToDisk();
            }
        }
        return instance;
    }

    public static synchronized void saveToDisk() {
        if (instance == null) return;
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(STORE_FILE))) {
            oos.writeObject(instance);
        } catch (Exception ignored) {
        }
    }

    private void seed() {
        // Users: Admin, Staff, Customer
        Admin admin = new Admin(1, "admin@tokba.com", "admin1234", "TokBa Admin", "+60123450001", "900101100001", 1);
        Staff staff = new Staff(2, "staff@tokba.com", "staff1234", "Ali Maintenance", "+60123450002", "920202100002", "Site Technician");
        Customer cust = new Customer(3, "camper@tokba.com", "camper1234", "Jamal Abdillah", "+60123456789", "051004141234", "Shah Alam, Selangor");
        users.put(admin.getUserID(), admin);
        users.put(staff.getUserID(), staff);
        users.put(cust.getUserID(), cust);

        // Accommodations plotted onto the exact campsite map (mapXPosition %, mapYPosition %)
        addPlot(1,  "1",      "Plot", 33.0, 31.0, 4,  65.0);
        addPlot(2,  "2",      "Plot", 28.0, 20.0, 4,  65.0);
        addPlot(3,  "3",      "Plot", 37.0, 20.0, 4,  65.0);
        addPlot(4,  "4",      "Plot", 54.0, 34.0, 4,  65.0);
        addPlot(5,  "5",      "Plot", 53.0, 50.0, 4,  65.0);
        addPlot(6,  "6",      "Plot", 59.0, 59.0, 4,  65.0);
        addPlot(7,  "7",      "Plot", 68.0, 59.0, 4,  65.0);
        addPlot(8,  "8",      "Plot", 58.0, 69.0, 4,  65.0);
        addPlot(9,  "9",      "Plot", 66.0, 69.0, 4,  65.0);
        addPlot(10, "10",     "Plot", 77.0, 59.0, 4,  65.0);
        addPlot(11, "11",     "Plot", 74.0, 69.0, 4,  65.0);
        addPlot(12, "12",     "Plot", 82.0, 69.0, 4,  65.0);
        addPlot(13, "13",     "Plot", 77.0, 79.0, 4,  65.0);
        addPlot(14, "20",     "Plot", 37.0, 10.0, 4,  65.0);
        addPlot(15, "HALL 2", "Hall", 67.0, 79.0, 15, 90.0);

        // Utilities (Add-ons)
        Utility bbq = new Utility(1, "BBQ Pit Rental", 25.00, "Includes grill net and 1 bag of charcoal", "Active");
        bbq.setMaxQuantity(2);
        Utility ext = new Utility(2, "20m Power Extension Reel", 10.00, "For tent basic lighting & phone charging", "Active");
        ext.setMaxQuantity(2);
        Utility car = new Utility(3, "Extra Car Parking", 5.00, "Additional vehicle beyond 1 car per tent", "Active");
        car.setMaxQuantity(2);
        utilities.put(1, bbq);
        utilities.put(2, ext);
        utilities.put(3, car);

        // Announcements
        announcements.put(1, new Announcement(1, "Heavy Rain & River Safety Notice",
                "Campers are advised to pitch tents away from the lower riverbank during heavy evening rain. Life jackets are available at the main counter.",
                "WEATHER FORECAST ALERT", "2026-12-01", "", "Active"));
        announcements.put(2, new Announcement(2, "Zone B Toilet Upgrade Completed",
                "Our newly renovated shower and prayer room facilities near Zone B are now open 24 hours with upgraded water pressure.",
                "GENERAL INFO", "2026-11-28", "", "Active"));

        // FAQs
        faqs.put(1, new FAQ(1, "Pricing", "price cost rate", "Tent plots are RM65 (2D1N) or RM130 (3D2N) per tent. Mini Dewan / Hall 2 is RM90. A RM10/tent rubbish deposit and RM3/night sustainability fee apply."));
        faqs.put(2, new FAQ(2, "Policies", "pet dog cat", "Yes, Tok'Ba Campsite is pet-friendly and eco-aware. Please keep pets under control and clean up after them."));
        faqs.put(3, new FAQ(3, "Parking", "park car", "Yes, free parking is provided. 1 tent includes 1 car; another car is an RM5 add-on."));
        faqs.put(4, new FAQ(4, "Schedule", "check-in checkin check in checkout", "Check-in is at 9:00 AM and check-out is at 3:00 PM. Late check-out will be charged."));

        // Sample Confirmed Reservations (shows plots 2 and 7 as Booked on the map, matching design)
        Reservation r1 = new Reservation();
        r1.setReservationID(1001);
        r1.setCustomerID(3);
        r1.setCustomerName("Jamal Abdillah");
        r1.setEmail("camper@tokba.com");
        r1.setPhone("+60123456789");
        r1.setIdNo("051004141234");
        r1.setReservationDate("2026-12-01");
        r1.setCheckInDate("2026-12-05");
        r1.setCheckOutDate("2026-12-07");
        r1.setDays(2);
        r1.setAdults(2);
        r1.setKids(1);
        r1.setTotalPax(3);
        r1.setSiteNo("2, 7");
        r1.setAddOn("BBQ Pit Rental x1");
        r1.setAddOnQty(1);
        r1.setAddOnStartDate("2026-12-05");
        r1.setAddOnEndDate("2026-12-06");
        r1.setPricingTotal(285.00);
        r1.setAmountDue(285.00);
        r1.setAmountPaid(285.00);
        r1.setPaymentTier("full");
        r1.setReservationStatus("Confirmed");
        r1.setPaymentStatus("Paid");
        r1.setFbAddress("fb.com/jamal.camper");
        r1.setCarRegNo("WXY 4567");
        reservations.put(r1.getReservationID(), r1);

        // Sample Review
        Review rev = new Review();
        rev.setReviewID(1);
        rev.setReservationID(1001);
        rev.setCustomerName("Jamal Abdillah");
        rev.setStarRating(5);
        rev.setDescription("Peaceful riverside campsite with crystal clear water and friendly owner support!");
        rev.setDate("2026-11-28");
        rev.setVerified(true);
        reviews.put(1, rev);

        // Sample Maintenance Task
        MaintenanceTask mt = new MaintenanceTask();
        mt.setMaintenanceID(1);
        mt.setTargetType("Section A");
        mt.setCategory("Infrastructure");
        mt.setPriorityLevel("High");
        mt.setTargetScheduledDate("2026-12-05");
        mt.setTaskDescription("Inspect and tighten riverside wooden footbridge planks.");
        mt.setExecutionStatus("Pending");
        mt.addHistory("2026-12-01", "Pending", "TokBa Admin", "Task scheduled.");
        maintenanceTasks.put(1, mt);

        // Sample Complaint
        Complaint cp = new Complaint();
        cp.setComplaintID(1);
        cp.setCustomerID(3);
        cp.setCustomerName("Jamal Abdillah");
        cp.setCampsiteLocation("Zone B - Timber Ridge Slopes");
        cp.setIncidentDate("2026-11-26");
        cp.setCategoryClassification("Infrastructure");
        cp.setUrgencyLevel("Medium");
        cp.setDescription("Power socket #3 near Zone B shelter tripped overnight.");
        cp.setStatus("Pending");
        complaints.put(1, cp);
    }

    private void addPlot(int id, String name, String type, double x, double y, int cap, double price) {
        accommodations.put(id, new Accommodation(id, name, type, x, y, cap, price, "Active"));
    }
}