package com.monkcommerce.coupon;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.ws.rs.BadRequestException;

import org.json.JSONArray;
import org.json.JSONObject;

import com.monkcommerce.coupon.coupontypes.BxGyCoupon;
import com.monkcommerce.coupon.coupontypes.CartCoupon;
import com.monkcommerce.coupon.coupontypes.CouponType;
import com.monkcommerce.coupon.coupontypes.ProductCoupon;
import com.monkcommerce.util.Constants;
import com.monkcommerce.util.DBUtil;
import com.monkcommerce.util.Util;

public class Coupon {
    public static JSONArray getAllCoupons() throws SQLException{
        JSONArray productCoupons = ProductCoupon.getAllProductCoupons();
        JSONArray cartCoupons = CartCoupon.getAllCartCoupons();
        JSONArray buyxGetYCoupons = BxGyCoupon.getAllCoupons();
        JSONArray allCoupons = Util.concatJSONArrays(productCoupons,cartCoupons,buyxGetYCoupons);
        return allCoupons;
    }

    public static JSONObject getCouponDetails(int couponId) throws SQLException,BadRequestException{
        JSONArray couponDetails = DBUtil.getResultsAsJSONArray("SELECT * FROM COUPON WHERE ID="+couponId);
        if(couponDetails.length()==0){
            throw new BadRequestException("Coupon not found");
        }
        JSONObject couponInfo = couponDetails.getJSONObject(0);
        String couponType = CouponType.getCouponType(couponInfo.getInt(Constants.COUPON_TYPE_ID));
        JSONObject couponExtraDetails = new JSONObject();
        if(couponType.equals(Constants.PRODUCT_COUPON)){
            couponExtraDetails = ProductCoupon.getCouponDetails(couponId);
        }else if(couponType.equals(Constants.CART_COUPON)){
            couponExtraDetails = CartCoupon.getCouponDetails(couponId);
        }else if(couponType.equals(Constants.BUYX_GETY_COUPON)){
            couponExtraDetails = BxGyCoupon.getCouponDetails(couponId);
        }
        for(Object obj : couponExtraDetails.keySet()){
            String key = (String)obj;
            couponInfo.put(key,couponExtraDetails.get(key));
        }
        return couponInfo;
    }

    public static void deleteCoupon(int couponId) throws SQLException,BadRequestException{
        int deletedRows = DBUtil.executeQuery("DELETE FROM COUPON WHERE ID="+couponId);
        if(deletedRows==0){
            throw new BadRequestException("Coupon not found");
        }
    }

    public static void addCoupon(JSONObject payLoad) throws SQLException,BadRequestException,NullPointerException{
        Integer couponTypeId = payLoad.optIntegerObject(Constants.COUPON_TYPE_ID,null);
        if(couponTypeId==null){
            throw new BadRequestException("Missing Coupon Type ID");
        }
        String couponType = CouponType.getCouponType(couponTypeId);
        String description = payLoad.optString(Constants.DESCRIPTION,null);
        int couponId = 0;
        try(Connection con = DBUtil.getConnection();PreparedStatement ps = con.prepareStatement("INSERT INTO COUPON (COUPON_TYPE_ID,DESCRIPTION) VALUES (?,?);",Statement.RETURN_GENERATED_KEYS);){
            ps.setInt(1,couponTypeId);
            ps.setString(2,description);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    couponId = rs.getInt(1);
                }
            }
        }
        if(couponType.equals(Constants.PRODUCT_COUPON)){
            ProductCoupon.addCoupon(couponId,payLoad);
        }else if(couponType.equals(Constants.CART_COUPON)){
            CartCoupon.addCoupon(couponId,payLoad);
        }else if(couponType.equals(Constants.BUYX_GETY_COUPON)){
            BxGyCoupon.addCoupon(couponId,payLoad);
        }
    }

    public static void updateCoupon(int couponId,JSONObject payLoad) throws SQLException{
        JSONArray couponDetails = DBUtil.getResultsAsJSONArray("SELECT * FROM COUPON where ID="+couponId);
        if(couponDetails.length()==0){
            throw new BadRequestException("Coupon not found");  
        }
        String couponType = CouponType.getCouponType(couponDetails.getJSONObject(0).getInt(Constants.COUPON_TYPE_ID));
        if(couponType.equals(Constants.PRODUCT_COUPON)){
            ProductCoupon.updateCoupon(couponId,payLoad);
        }else if(couponType.equals(Constants.CART_COUPON)){
            CartCoupon.updateCoupon(couponId,payLoad);
        }else if(couponType.equals(Constants.BUYX_GETY_COUPON)){
            BxGyCoupon.updateCoupon(couponId,payLoad);
        }
    }
}
