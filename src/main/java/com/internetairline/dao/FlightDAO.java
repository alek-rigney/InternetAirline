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
}
