package com.monkcommerce.coupon.coupontypes;

import java.sql.SQLException;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.monkcommerce.util.Constants;
import com.monkcommerce.util.DBUtil;


public class CartCoupon {
    private Double threshold;
    private Double discount;
    private int couponId;
    private Double cartValue;

    public CartCoupon(JSONObject couponDetails){
        this.threshold = couponDetails.getDouble(Constants.THRESHOLD);
        this.discount = couponDetails.getDouble(Constants.DISCOUNT);
        this.couponId = couponDetails.getInt(Constants.COUPON_ID);
    }

    public void setCartValue(Double cartValue){
        this.cartValue = cartValue;
    }

    public boolean isCouponApplicable(){
        return this.cartValue>=this.threshold;
    }

    public Double getDiscountAmount(){
        return this.cartValue*(this.discount/100);
    }

    public int getCouponId(){
        return this.couponId;
    }

    public JSONObject getCouponApplicabilityDetails(){
        return new JSONObject()
                        .put(Constants.COUPON_ID,this.getCouponId())
                        .put(Constants.TYPE,Constants.CART_COUPON)
                        .put(Constants.DISCOUNT,this.getDiscountAmount());
    }

    public static JSONArray getAllCartCoupons() throws SQLException{
        return DBUtil.getResultsAsJSONArray("SELECT CART_COUPON.COUPON_ID,TYPE,COUPON.DESCRIPTION,DISCOUNT,THRESHOLD FROM COUPON left join COUPON_TYPE on COUPON_TYPE.ID = COUPON.COUPON_TYPE_ID inner join CART_COUPON on CART_COUPON.COUPON_ID = COUPON.ID");
    }

    public static void addCoupon(int couponId,JSONObject couponDetails) throws SQLException,JSONException{
        DBUtil.insertQuery("INSERT INTO CART_COUPON(COUPON_ID,THRESHOLD,DISCOUNT) values (?,?,?);", couponId,couponDetails.getDouble(Constants.THRESHOLD),couponDetails.getDouble(Constants.DISCOUNT));
    }

    public static void updateCoupon(int couponId,JSONObject couponDetails) throws SQLException{
        Double threshold = couponDetails.getDouble(Constants.THRESHOLD);
        Double discount = couponDetails.optDoubleObject(Constants.DISCOUNT,null);
        String updateQuery = "UPDATE CART_COUPON set THRESHOLD=(?),DISCOUNT=(?) where COUPON_ID=(?)";
        DBUtil.insertQuery(updateQuery, threshold,discount,couponId);
    }
    
    public static JSONObject getCouponDetails(int couponId) throws SQLException,JSONException{
        JSONArray couponDetails = DBUtil.getResultsAsJSONArray("SELECT THRESHOLD,DISCOUNT,COUPON_ID FROM CART_COUPON WHERE CART_COUPON.COUPON_ID="+couponId);
        return couponDetails.getJSONObject(0).put(Constants.TYPE,Constants.CART_COUPON);
    }
}
