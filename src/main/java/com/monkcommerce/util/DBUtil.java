package com.monkcommerce.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.json.JSONArray;
import org.json.JSONObject;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DBUtil {
    private static DataSource dataSource;

    static{
        initConnection();
    }

    public static int executeQuery(String query) throws SQLException{
        try(Connection conn = getConnection();PreparedStatement pstmt = conn.prepareStatement(query);){
            return pstmt.executeUpdate();
        }
    }

    public static int insertQuery(String query,Object... params)  throws SQLException{
        try(Connection conn = getConnection();PreparedStatement pstmt = conn.prepareStatement(query);){
            for(int i = 0;i<params.length;i++){
                pstmt.setObject(i+1, params[i]);
            }
            return pstmt.executeUpdate();
        }
    }

    public static JSONArray getResultsAsJSONArray(String query) throws SQLException{
        try(Connection conn = getConnection();PreparedStatement pstmt = conn.prepareStatement(query);ResultSet rs = pstmt.executeQuery();) {
            ResultSetMetaData rsmd = rs.getMetaData();
            int columnCount = rsmd.getColumnCount();
            JSONArray jsonArray = new JSONArray();
            while (rs.next()) {
                JSONObject obj = new JSONObject();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = rsmd.getColumnName(i);
                    Object columnValue = rs.getObject(i);
                    obj.put(columnName, columnValue);
                }
                jsonArray.put(obj);
            }
            return jsonArray;
        }
    }

    public static Connection getConnection() throws SQLException{
        if(dataSource==null){
            throw new SQLException("Failed to connect to DB");
        }
        return dataSource.getConnection();
    }

    private static void initConnection() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/monk_commerce");
        config.setUsername("root");
        config.setPassword("");
        config.setMaximumPoolSize(10);
        dataSource = new HikariDataSource(config);
    }

}