package com.monkcommerce.coupon.coupontypes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.collections4.BidiMap;
import org.apache.commons.collections4.bidimap.DualHashBidiMap;
import org.json.JSONArray;
import org.json.JSONObject;

import com.monkcommerce.util.Constants;
import com.monkcommerce.util.DBUtil;
import com.monkcommerce.util.Util;

public class CouponType {
    private static BidiMap<String, Integer> couponTypeMap = new DualHashBidiMap<>();
    private static String INSERT_COUPON_TYPE_QUERY = "INSERT INTO COUPON_TYPE (TYPE,TITLE,DESCRIPTION) VALUES (?,?,?)";
    private static JSONArray allCouponTypes = new JSONArray();
    private static Map<Integer, JSONObject> couponInfo = new HashMap<>();

    static {
        try {
            CouponType.allCouponTypes = DBUtil.getResultsAsJSONArray("Select * FROM COUPON_TYPE");
            for (int i = 0; i < CouponType.allCouponTypes.length(); i++) {
                JSONObject couponDetails = CouponType.allCouponTypes.getJSONObject(i);
                int couponTypeId = couponDetails.getInt(Constants.ID);
                String couponType = couponDetails.getString(Constants.TYPE);
                couponTypeMap.put(couponType, couponTypeId);
                couponInfo.put(couponTypeId, couponDetails);
            }
        } catch (SQLException e) {
            couponTypeMap = null;
        }
    }

    public static String getCouponType(Integer code) throws NullPointerException {
        String couponType = couponTypeMap.getKey(code);
        if (couponType == null) {
            throw new NullPointerException("Coupon Type Not Found");
        }
        return couponType;
    }

    public static int getCouponId(String couponType) throws NullPointerException {
        Util.isNullOrEmpty(couponType);
        Integer couponTypeId = couponTypeMap.getOrDefault(couponType, null);
        if (couponTypeId == null) {
            throw new NullPointerException("Coupon Type Not Found");
        }
        return couponTypeId;
    }

    public static JSONArray getAllCouponTypes() {
        return CouponType.allCouponTypes;
    }

    public static JSONObject getCouponDetails(int couponTypeId) throws SQLException {
        if (CouponType.couponInfo.getOrDefault(couponTypeId, null) == null) {
            throw new NullPointerException("Coupon Type ID Not Found");
        }
        return CouponType.couponInfo.get(couponTypeId);
    }

    public static synchronized void addCouponType(JSONObject couponType) throws SQLException {
        String couponName = couponType.getString("COUPON_TYPE");
        String couponTitle = couponType.getString("COUPON_NAME");
        String description = couponType.getString("DESCRIPTION");
        try (Connection con = DBUtil.getConnection();) {
            PreparedStatement pstmt = con.prepareStatement(INSERT_COUPON_TYPE_QUERY);
            pstmt.setString(1, couponName);
            pstmt.setString(2, couponTitle);
            pstmt.setString(3, description);
            pstmt.executeUpdate();
        }
    }
}