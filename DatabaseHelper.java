package com.example.guestouse;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.HashMap;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "guesthouse.db";
    private static final int DATABASE_VERSION = 1;

    // Table names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_GUESTS = "guests";
    public static final String TABLE_ROOMS = "rooms";
    public static final String TABLE_BOOKINGS = "bookings";
    public static final String TABLE_INVOICES = "invoices";
    public static final String TABLE_SERVICES = "services";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "email TEXT UNIQUE, " +
                "password TEXT, " +
                "role TEXT)");

        // Create Guests Table
        db.execSQL("CREATE TABLE " + TABLE_GUESTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "cnic TEXT, " +
                "phone TEXT, " +
                "email TEXT)");

        // Create Rooms Table
        db.execSQL("CREATE TABLE " + TABLE_ROOMS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "room_number TEXT UNIQUE, " +
                "room_type TEXT, " +
                "price REAL, " +
                "status TEXT)");

        // Create Bookings Table
        db.execSQL("CREATE TABLE " + TABLE_BOOKINGS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "guest_id INTEGER, " +
                "room_id INTEGER, " +
                "check_in TEXT, " +
                "check_out TEXT, " +
                "status TEXT, " +
                "FOREIGN KEY(guest_id) REFERENCES guests(id), " +
                "FOREIGN KEY(room_id) REFERENCES rooms(id))");

        // Create Invoices Table
        db.execSQL("CREATE TABLE " + TABLE_INVOICES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "booking_id INTEGER, " +
                "total_amount REAL, " +
                "status TEXT, " +
                "FOREIGN KEY(booking_id) REFERENCES bookings(id))");

        // Create Services Table
        db.execSQL("CREATE TABLE " + TABLE_SERVICES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "room_number TEXT, " +
                "service_name TEXT, " +
                "status TEXT, " +
                "cost REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GUESTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROOMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INVOICES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SERVICES);
        onCreate(db);
    }

    // --- USER METHODS ---

    public boolean registerUser(String name, String email, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("email", email);
        cv.put("password", password);
        cv.put("role", role);
        long result = db.insert(TABLE_USERS, null, cv);
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE email=? AND password=?", new String[]{email, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public String getUserRole(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT role FROM " + TABLE_USERS + " WHERE email=? AND password=?", new String[]{email, password});
        String role = "Guest";
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int colIdx = cursor.getColumnIndex("role");
                if (colIdx != -1) {
                    role = cursor.getString(colIdx);
                }
            }
            cursor.close();
        }
        return role;
    }

    // --- GUEST METHODS ---

    public boolean addGuest(String name, String cnic, String phone, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("cnic", cnic);
        cv.put("phone", phone);
        cv.put("email", email);
        long result = db.insert(TABLE_GUESTS, null, cv);
        return result != -1;
    }

    public Cursor getGuestByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_GUESTS + " WHERE email=?", new String[]{email});
    }

    public Cursor getAllGuests() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_GUESTS + " ORDER BY id DESC", null);
    }

    // --- ROOM METHODS ---

    public boolean addRoom(String roomNumber, String roomType, double price) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("room_number", roomNumber);
        cv.put("room_type", roomType);
        cv.put("price", price);
        cv.put("status", "Available");
        long result = db.insert(TABLE_ROOMS, null, cv);
        return result != -1;
    }

    public Cursor getAllRooms() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ROOMS + " ORDER BY room_number ASC", null);
    }

    public Cursor getAvailableRooms() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ROOMS + " WHERE status='Available' ORDER BY room_number ASC", null);
    }

    public void updateRoomStatus(int roomId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", status);
        db.update(TABLE_ROOMS, cv, "id=?", new String[]{String.valueOf(roomId)});
    }

    public void updateRoomStatusByNumber(String roomNumber, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", status);
        db.update(TABLE_ROOMS, cv, "room_number=?", new String[]{roomNumber});
    }

    // --- BOOKING METHODS ---

    public long createBooking(int guestId, int roomId, String checkIn, String checkOut) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("guest_id", guestId);
        cv.put("room_id", roomId);
        cv.put("check_in", checkIn);
        cv.put("check_out", checkOut);
        cv.put("status", "Confirmed");
        return db.insert(TABLE_BOOKINGS, null, cv);
    }

    public Cursor getAllBookings() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT b.id, b.check_in, b.check_out, b.status, g.name AS guest_name, r.room_number, r.room_type, r.price " +
                "FROM " + TABLE_BOOKINGS + " b " +
                "JOIN " + TABLE_GUESTS + " g ON b.guest_id = g.id " +
                "JOIN " + TABLE_ROOMS + " r ON b.room_id = r.id " +
                "ORDER BY b.id DESC";
        return db.rawQuery(query, null);
    }

    public Cursor getBookingsByStatus(String status) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT b.id, b.check_in, b.check_out, b.status, b.room_id, g.name AS guest_name, r.room_number, r.room_type, r.price " +
                "FROM " + TABLE_BOOKINGS + " b " +
                "JOIN " + TABLE_GUESTS + " g ON b.guest_id = g.id " +
                "JOIN " + TABLE_ROOMS + " r ON b.room_id = r.id " +
                "WHERE b.status=? " +
                "ORDER BY b.id DESC";
        return db.rawQuery(query, new String[]{status});
    }

    public void updateBookingStatus(int bookingId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", status);
        db.update(TABLE_BOOKINGS, cv, "id=?", new String[]{String.valueOf(bookingId)});
    }

    // --- INVOICE METHODS ---

    public boolean createInvoice(long bookingId, double totalAmount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("booking_id", bookingId);
        cv.put("total_amount", totalAmount);
        cv.put("status", "Unpaid");
        long result = db.insert(TABLE_INVOICES, null, cv);
        return result != -1;
    }

    public Cursor getAllInvoices() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT i.id, i.total_amount, i.status, g.name AS guest_name " +
                "FROM " + TABLE_INVOICES + " i " +
                "JOIN " + TABLE_BOOKINGS + " b ON i.booking_id = b.id " +
                "JOIN " + TABLE_GUESTS + " g ON b.guest_id = g.id " +
                "ORDER BY i.id DESC";
        return db.rawQuery(query, null);
    }

    public void markInvoicePaid(int invoiceId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", "Paid");
        db.update(TABLE_INVOICES, cv, "id=?", new String[]{String.valueOf(invoiceId)});
    }

    // --- SERVICE METHODS ---

    public boolean addService(String roomNumber, String serviceName, double cost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("room_number", roomNumber);
        cv.put("service_name", serviceName);
        cv.put("status", "Pending");
        cv.put("cost", cost);
        long result = db.insert(TABLE_SERVICES, null, cv);
        return result != -1;
    }

    public Cursor getAllServices() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_SERVICES + " ORDER BY id DESC", null);
    }

    public void completeService(int serviceId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", "Completed");
        db.update(TABLE_SERVICES, cv, "id=?", new String[]{String.valueOf(serviceId)});
    }

    public Cursor getAllRoomsWithFreeDate() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.id, r.room_number, r.room_type, r.price, r.status, " +
                "(SELECT b.check_out FROM bookings b WHERE b.room_id = r.id AND (b.status = 'Confirmed' OR b.status = 'Checked In') ORDER BY b.id DESC LIMIT 1) AS free_date " +
                "FROM rooms r " +
                "ORDER BY r.room_number ASC";
        return db.rawQuery(query, null);
    }

    public Cursor getServicesForGuest(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT s.* FROM " + TABLE_SERVICES + " s " +
                "WHERE s.room_number IN (SELECT r.room_number FROM " + TABLE_BOOKINGS + " b " +
                "JOIN " + TABLE_GUESTS + " g ON b.guest_id = g.id " +
                "JOIN " + TABLE_ROOMS + " r ON b.room_id = r.id " +
                "WHERE g.email=? AND (b.status='Confirmed' OR b.status='Checked In')) " +
                "ORDER BY s.id DESC";
        return db.rawQuery(query, new String[]{email});
    }

    public ArrayList<String> getRoomNumbersBookedByGuest(String email) {
        ArrayList<String> rooms = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.room_number FROM " + TABLE_BOOKINGS + " b " +
                "JOIN " + TABLE_GUESTS + " g ON b.guest_id = g.id " +
                "JOIN " + TABLE_ROOMS + " r ON b.room_id = r.id " +
                "WHERE g.email=? AND (b.status='Confirmed' OR b.status='Checked In')";
        Cursor cursor = db.rawQuery(query, new String[]{email});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                rooms.add(cursor.getString(0));
            }
            cursor.close();
        }
        return rooms;
    }

    public Cursor getServicesForRoom(String roomNumber) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_SERVICES + " WHERE room_number=?", new String[]{roomNumber});
    }

    public String getRoomTypeByNumber(String roomNumber) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT room_type FROM " + TABLE_ROOMS + " WHERE room_number=?", new String[]{roomNumber});
        String type = "";
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                type = cursor.getString(0);
            }
            cursor.close();
        }
        return type;
    }

    // --- REPORTS & STATS ---

    public double getTotalRevenue() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(total_amount) FROM " + TABLE_INVOICES + " WHERE status='Paid'", null);
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    public int getOccupiedRoomsCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ROOMS + " WHERE status='Occupied'", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public int getTotalRoomsCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ROOMS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public int getNewBookingsCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_BOOKINGS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
}
