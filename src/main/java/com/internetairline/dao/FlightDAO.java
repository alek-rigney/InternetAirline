package com.internetairline.dao;

import com.internetairline.model.City;
import com.internetairline.model.Flight;
import com.internetairline.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FlightDAO {
    /*
     * FlightDAO is the class that we use to search for flights from the home page,
     * also uses SQL to populate the cities on the home page
     * able to get cities, search for departure & return flights, get cities and
     * flights by id,
     * calculate flight prices, also has info for "Great Deals" page, with a set
     * seed of fid,
     * falling back to the 10 cheapest flights
     */

    public List<City> getCities() throws SQLException {
        /* get a list of all cities in alphabetical order */
        String sql = "SELECT cityid, title, state FROM City ORDER BY title, state";
        List<City> cities = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                cities.add(new City(
                        rs.getInt("cityid"),
                        rs.getString("title").trim(),
                        rs.getString("state").trim()));
            }
        }
        return cities;
    }

    public City getCityById(Connection conn, int cityId) {
        /* select city using id as key, passing connection to use */
        String sql = "SELECT cityid, title, state FROM City WHERE cityid = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cityId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new City(
                            rs.getInt("cityid"),
                            rs.getString("title").trim(),
                            rs.getString("state").trim());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new City(cityId, "City #" + cityId, "");
    }

    public City getCityById(int cityId) {
        /* select city by id with only id as parameter */
        try (Connection conn = DatabaseUtil.getConnection()) {
            return getCityById(conn, cityId);
        } catch (SQLException e) {
            e.printStackTrace();
            return new City(cityId, "City #" + cityId, "");
        }
    }

    public List<Flight> searchDepartureFlights(int origin, int destination, String departureDate) {
        /*
         * search for departure flights, origin adn destinatiopn are the city id's not
         * string name
         */
        String sql = "SELECT fid, fnumber, fdate, ftime, price, class, capacity, available, orig, dest " +
                "FROM Flight WHERE orig = ? AND dest = ? AND fdate = ? " +
                "ORDER BY ftime";
        List<Flight> flights = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, origin);
            stmt.setInt(2, destination);
            stmt.setString(3, departureDate);
            // set ?s to the three values

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Flight flight = new Flight(
                            rs.getInt("fid"),
                            rs.getInt("fnumber"),
                            rs.getString("fdate"),
                            rs.getString("ftime"),
                            rs.getDouble("price"),
                            rs.getInt("class"),
                            rs.getInt("capacity"),
                            rs.getInt("available"),
                            rs.getInt("orig"),
                            rs.getInt("dest"));
                    flight.setOrigCity(getCityById(conn, flight.getOrig()));
                    flight.setDestCity(getCityById(conn, flight.getDest()));
                    flights.add(flight);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return flights;
    }

    public List<Flight> searchReturnFlights(int dFlightId, String returnDate) {
        /* search for return flights with same id as departure flight */
        String sql = "SELECT G.fid, G.fnumber, G.fdate, G.ftime, G.orig, G.dest, G.class, G.price, G.capacity, G.available "
                +
                "FROM Flight F, Flight G " +
                "WHERE F.fid = ? AND F.orig = G.dest AND F.dest = G.orig AND G.fdate = ? " +
                "ORDER BY G.ftime";
        List<Flight> flights = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, dFlightId);
            stmt.setString(2, returnDate);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Flight flight = new Flight(
                            rs.getInt("fid"),
                            rs.getInt("fnumber"),
                            rs.getString("fdate"),
                            rs.getString("ftime"),
                            rs.getDouble("price"),
                            rs.getInt("class"),
                            rs.getInt("capacity"),
                            rs.getInt("available"),
                            rs.getInt("orig"),
                            rs.getInt("dest"));
                    flight.setOrigCity(getCityById(conn, flight.getOrig()));
                    flight.setDestCity(getCityById(conn, flight.getDest()));
                    flights.add(flight);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return flights;
    }

    public List<Flight> getGreatDeals() {
        /* generate great deals page, using arbitrary best deals, */
        String sql = "SELECT fid, fnumber, fdate, ftime, price, class, capacity, available, orig, dest " +
                "FROM Flight " +
                "WHERE fid IN (1, 2, 3, 4, 5, 7, 8, 11, 15, 17, 19, 22, 23, 24, 25) " +
                "AND fdate >= CURRENT_DATE " +
                "ORDER BY fdate, ftime";
        List<Flight> flights = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                    ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Flight flight = new Flight(
                            rs.getInt("fid"),
                            rs.getInt("fnumber"),
                            rs.getString("fdate"),
                            rs.getString("ftime"),
                            rs.getDouble("price"),
                            rs.getInt("class"),
                            rs.getInt("capacity"),
                            rs.getInt("available"),
                            rs.getInt("orig"),
                            rs.getInt("dest"));
                    flight.setOrigCity(getCityById(conn, flight.getOrig()));
                    flight.setDestCity(getCityById(conn, flight.getDest()));
                    flights.add(flight);
                }
            }

            // Fallback: If the specific designated IDs return empty, fetch top affordable
            // flights for upcoming dates
            if (flights.isEmpty()) {
                String fallbackSql = "SELECT fid, fnumber, fdate, ftime, price, class, capacity, available, orig, dest "
                        +
                        "FROM Flight WHERE fdate >= CURRENT_DATE ORDER BY price ASC LIMIT 10";
                try (PreparedStatement stmt = conn.prepareStatement(fallbackSql);
                        ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Flight flight = new Flight(
                                rs.getInt("fid"),
                                rs.getInt("fnumber"),
                                rs.getString("fdate"),
                                rs.getString("ftime"),
                                rs.getDouble("price"),
                                rs.getInt("class"),
                                rs.getInt("capacity"),
                                rs.getInt("available"),
                                rs.getInt("orig"),
                                rs.getInt("dest"));
                        flight.setOrigCity(getCityById(conn, flight.getOrig()));
                        flight.setDestCity(getCityById(conn, flight.getDest()));
                        flights.add(flight);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return flights;
    }

    public Flight getById(int flightId) {
        /* search for flight by fid */
        String sql = "SELECT fid, fnumber, fdate, ftime, price, class, capacity, available, orig, dest " +
                "FROM Flight WHERE fid = ?";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, flightId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Flight flight = new Flight(
                            rs.getInt("fid"),
                            rs.getInt("fnumber"),
                            rs.getString("fdate"),
                            rs.getString("ftime"),
                            rs.getDouble("price"),
                            rs.getInt("class"),
                            rs.getInt("capacity"),
                            rs.getInt("available"),
                            rs.getInt("orig"),
                            rs.getInt("dest"));
                    flight.setOrigCity(getCityById(conn, flight.getOrig()));
                    flight.setDestCity(getCityById(conn, flight.getDest()));
                    return flight;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public double calculatePrice(Flight departureFlight, Flight returnFlight, int quantity, boolean isRoundTrip) {
        /* simple price calculator helper to account for round trip discount */
        if (departureFlight == null) {
            return 0.0;
        }
        if (quantity < 1) {
            quantity = 1;
        }

        if (isRoundTrip && returnFlight != null) {
            double roundTripSum = departureFlight.getPrice() + returnFlight.getPrice();
            return roundTripSum * 0.60 * quantity; // 40% discount
        } else {
            return departureFlight.getPrice() * quantity;
        }
    }

}
