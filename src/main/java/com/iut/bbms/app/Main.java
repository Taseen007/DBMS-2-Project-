package com.iut.bbms.app;

import com.iut.bbms.dao.*;
import com.iut.bbms.model.*;
import com.iut.bbms.service.DonationService;
import com.iut.bbms.service.RequestService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final DonorDao donorDao = new JdbcDonorDao();
    private static final PatientDao patientDao = new JdbcPatientDao();
    private static final InventoryDao inventoryDao = new JdbcInventoryDao();
    private static final RequestDao requestDao = new JdbcRequestDao();
    private static final DonationService donationService = new DonationService();
    private static final RequestService requestService = new RequestService();

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Blood Bank Management System (Oracle + Java) ===");
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1) Register Donor");
            System.out.println("2) Register Patient");
            System.out.println("3) List Donors");
            System.out.println("4) Add Inventory (via donation procedure)");
            System.out.println("5) Create Blood Request");
            System.out.println("6) Process Request (PL/SQL)");
            System.out.println("7) Report: Expiring Units (next 7 days)");
            System.out.println("0) Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1": registerDonor(sc); break;
                    case "2": registerPatient(sc); break;
                    case "3": listDonors(); break;
                    case "4": addInventoryViaDonation(sc); break;
                    case "5": createRequest(sc); break;
                    case "6": processRequest(sc); break;
                    case "7": reportExpiring(); break;
                    case "0": running = false; break;
                    default: System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.err.println("DB Error: " + e.getMessage());
            }
        }
        System.out.println("Bye!");
    }

    private static void registerDonor(Scanner sc) throws SQLException {
        Donor d = new Donor();
        System.out.print("First name: "); d.setFirstName(sc.nextLine().trim());
        System.out.print("Last name: "); d.setLastName(sc.nextLine().trim());
        System.out.print("Blood type (A+,A-,B+,B-,AB+,AB-,O+,O-): ");
        d.setBloodType(parseType(sc.nextLine().trim()));
        System.out.print("Phone: "); d.setPhone(sc.nextLine().trim());
        System.out.print("Email: "); d.setEmail(sc.nextLine().trim());
        d.setDateOfBirth(LocalDate.of(2000,1,1));
        System.out.print("Gender (M/F): "); d.setGender(sc.nextLine().trim());
        d.setLastDonation(null);
        d.setEligible(true);
        long id = donorDao.create(d);
        System.out.println("Donor created with id=" + id);
    }

    private static void registerPatient(Scanner sc) throws SQLException {
        Patient p = new Patient();
        System.out.print("First name: "); p.setFirstName(sc.nextLine().trim());
        System.out.print("Last name: "); p.setLastName(sc.nextLine().trim());
        System.out.print("Blood type (A+,A-,B+,B-,AB+,AB-,O+,O-): ");
        p.setBloodType(parseType(sc.nextLine().trim()));
        System.out.print("Phone: "); p.setPhone(sc.nextLine().trim());
        System.out.print("Email: "); p.setEmail(sc.nextLine().trim());
        long id = patientDao.create(p);
        System.out.println("Patient created with id=" + id);
    }

    private static void listDonors() throws SQLException {
        List<Donor> donors = donorDao.findAll();
        System.out.println("Donors: " + donors.size());
        for (Donor d : donors) {
            System.out.println(d.getDonorId() + " - " + d.getFirstName() + " " + d.getLastName() + " (" + mapType(d.getBloodType()) + ")");
        }
    }

    private static void addInventoryViaDonation(Scanner sc) throws SQLException {
        System.out.print("Donor ID: "); long donorId = Long.parseLong(sc.nextLine().trim());
        System.out.print("Bank ID: "); long bankId = Long.parseLong(sc.nextLine().trim());
        System.out.print("Blood type (A+,A-,B+,B-,AB+,AB-,O+,O-): "); String bt = sc.nextLine().trim();
        System.out.print("Units donated: "); int units = Integer.parseInt(sc.nextLine().trim());
        long invId = donationService.processDonation(donorId, bankId, bt, units);
        System.out.println("Donation processed. Inventory ID = " + invId);
    }

    private static void createRequest(Scanner sc) throws SQLException {
        System.out.print("Patient ID: "); long patientId = Long.parseLong(sc.nextLine().trim());
        System.out.print("Required units: "); int units = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Blood type (A+,A-,B+,B-,AB+,AB-,O+,O-): "); BloodType bt = parseType(sc.nextLine().trim());
        BloodRequest r = new BloodRequest();
        r.setPatientId(patientId);
        r.setUnitsNeeded(units);
        r.setBloodType(bt);
        r.setStatus(RequestStatus.PENDING);
        long id = requestDao.create(r);
        System.out.println("Request created with id=" + id);
    }

    private static void processRequest(Scanner sc) throws SQLException {
        System.out.print("Request ID: "); long requestId = Long.parseLong(sc.nextLine().trim());
        RequestStatus status = requestService.processRequest(requestId);
        System.out.println("Result status: " + status);
    }

    private static void reportExpiring() throws SQLException {
        List<BloodInventory> list = inventoryDao.expiringInDays(7);
        System.out.println("Units expiring within 7 days: " + list.size());
        for (BloodInventory bi : list) {
            System.out.println("Inv#" + bi.getInventoryId() + " type=" + mapType(bi.getBloodType()) + " units=" + bi.getUnitsAvailable() + " expiry=" + bi.getExpiryDate());
        }
    }

    private static BloodType parseType(String s) {
        switch (s) {
            case "A+": return BloodType.A_POS;
            case "A-": return BloodType.A_NEG;
            case "B+": return BloodType.B_POS;
            case "B-": return BloodType.B_NEG;
            case "AB+": return BloodType.AB_POS;
            case "AB-": return BloodType.AB_NEG;
            case "O+": return BloodType.O_POS;
            case "O-": return BloodType.O_NEG;
            default: return null;
        }
    }
    private static String mapType(BloodType t) {
        if (t == null) return "?";
        switch (t) {
            case A_POS: return "A+";
            case A_NEG: return "A-";
            case B_POS: return "B+";
            case B_NEG: return "B-";
            case AB_POS: return "AB+";
            case AB_NEG: return "AB-";
            case O_POS: return "O+";
            case O_NEG: return "O-";
            default: return "?";
        }
    }
}
