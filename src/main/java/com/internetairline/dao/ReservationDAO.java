package com.internetairline.dao;

import com.internetairline.model.Customer;
import com.internetairline.model.Reservation;
import com.internetairline.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class ReservationDAO {

    public static class ReservationResult {
        /* internal class to send back with only relevant details */
        private final boolean success;
        private final int ordernum;
        private final String errorMessage;
        private final Customer customer;

        public ReservationResult(boolean success, int ordernum, String errorMessage, Customer customer) {
            this.success = success;
            this.ordernum = ordernum;
            this.errorMessage = errorMessage;
            this.customer = customer;
        }

        public boolean isSuccess() {
            return success;
        }

        public int getOrdernum() {
            return ordernum;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public Customer getCustomer() {
            return customer;
        }
    }

    public ReservationResult submitReservation(Reservation reservation) {
        /*
         * entire reservation searching algorithm, use commits on connection to abort if
         * transaction fails
         * insert into reservation table, check for valid number of seats, then return
         * info for confirmed checkout
         */
        if (reservation == null) {
            return new ReservationResult(false, -1, "Reservation data is missing.", null);
        }

        String insertSql = "INSERT INTO Reservation (cid, dfid, rfid, qty, cardnum, cardmonth, cardyear, order_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_DATE)";

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false); // Begin transaction

            boolean triggersActive = DatabaseUtil.hasReservationTriggers(conn);

            // Insert reservation
            try (PreparedStatement stmt = conn.prepareStatement(insertSql)) {
                stmt.setInt(1, reservation.getCid());
                stmt.setInt(2, reservation.getDepartureFlightId());
                if (reservation.getReturnFlightId() != null && reservation.getReturnFlightId() > 0) {
                    stmt.setInt(3, reservation.getReturnFlightId());
                } else {
                    stmt.setNull(3, Types.INTEGER);
                }
                stmt.setInt(4, reservation.getQuantity());
                stmt.setString(5, reservation.getCardNum().replaceAll("\\s+", ""));
                stmt.setInt(6, reservation.getCardMonth());
                stmt.setInt(7, reservation.getCardYear());

                stmt.executeUpdate();
            }

            // If database triggers were not installed (e.g. embedded H2), decrement
            // availability in transaction
            if (!triggersActive) {
                String updateAvailSql = "UPDATE Flight SET available = available - ? WHERE fid = ?";
                try (PreparedStatement stmt = conn.prepareStatement(updateAvailSql)) {
                    stmt.setInt(1, reservation.getQuantity());
                    stmt.setInt(2, reservation.getDepartureFlightId());
                    stmt.executeUpdate();

                    if (reservation.getReturnFlightId() != null && reservation.getReturnFlightId() > 0) {
                        stmt.setInt(1, reservation.getQuantity());
                        stmt.setInt(2, reservation.getReturnFlightId());
                        stmt.executeUpdate();
                    }
                }
            }

            // Check if available seats became negative
            boolean insufficientSeats = false;
            String checkSql = "SELECT fid, available FROM Flight WHERE fid = ?";
            try (PreparedStatement stmt = conn.prepareStatement(checkSql)) {
                stmt.setInt(1, reservation.getDepartureFlightId());
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        int available = rs.getInt("available");
                        if (available < 0) {
                            insufficientSeats = true;
                        }
                    }
                }

                if (!insufficientSeats && reservation.getReturnFlightId() != null
                        && reservation.getReturnFlightId() > 0) {
                    stmt.setInt(1, reservation.getReturnFlightId());
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            int available = rs.getInt("available");
                            if (available < 0) {
                                insufficientSeats = true;
                            }
                        }
                    }
                }
            }

            if (insufficientSeats) {
                conn.rollback();
                return new ReservationResult(
                        false,
                        -1,
                        "Transaction aborted: There are not enough seats remaining on the selected flight to fulfill your order.",
                        null);
            }

            // Commit transaction
            conn.commit();

            // Retrieve incremented order number
            int ordernum = -1;
            String getOrderSql = "SELECT ordernum FROM Reservation WHERE cid = ? ORDER BY ordernum DESC";
            try (PreparedStatement stmt = conn.prepareStatement(getOrderSql)) {
                stmt.setInt(1, reservation.getCid());
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        ordernum = rs.getInt("ordernum");
                        reservation.setOrdernum(ordernum);
                    }
                }
            }

            // Use cid (inserted earlier) to search for the matching user
            Customer customer = null;
            String getCustomerSql = "SELECT cid, cname, email, address, password FROM Customer WHERE cid = ?";
            try (PreparedStatement stmt = conn.prepareStatement(getCustomerSql)) {
                stmt.setInt(1, reservation.getCid());
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        customer = new Customer(
                                rs.getInt("cid"),
                                rs.getString("cname").trim(),
                                rs.getString("email").trim(),
                                rs.getString("address") != null ? rs.getString("address").trim() : "",
                                "");
                    }
                }
            }

            return new ReservationResult(true, ordernum, null, customer);

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            e.printStackTrace();
            return new ReservationResult(false, -1, "Database transaction error: " + e.getMessage(), null);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }
    }
}
