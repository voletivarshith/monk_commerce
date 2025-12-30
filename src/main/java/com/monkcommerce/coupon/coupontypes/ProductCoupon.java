package com.monkcommerce.coupon.coupontypes;

import java.sql.SQLException;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.monkcommerce.util.Constants;
import com.monkcommerce.util.DBUtil;
public class ProductCoupon {
    private int productId;
    private int couponId;
    private double discount;
    private double productValue;
    public ProductCoupon(JSONObject coupon) {
        this.couponId = coupon.getInt(Constants.COUPON_ID);
        this.productId = coupon.getInt(Constants.PRODUCT_ID);
        this.discount = coupon.getDouble(Constants.DISCOUNT);
    }

    public int getProductId(){
        return this.productId;
    }

    public int getCouponId(){
        return this.couponId;
    }

    public void setProductValue(Double productValue){
        this.productValue = productValue;
    }

    public double getDiscount(){
        return this.productValue*(this.discount/100);
    }

    public JSONObject getCouponApplicabilityDetails(){
        return new JSONObject()
                        .put(Constants.COUPON_ID,this.getCouponId())
                        .put(Constants.TYPE,Constants.PRODUCT_COUPON)
                        .put(Constants.DISCOUNT,this.getDiscount());
    }
    
    public static JSONArray getAllProductCoupons() throws SQLException{
        return DBUtil.getResultsAsJSONArray("SELECT TYPE,PRODUCT_COUPON.COUPON_ID,COUPON.DESCRIPTION,PRODUCT_ID,DISCOUNT FROM COUPON INNER JOIN PRODUCT_COUPON on PRODUCT_COUPON.COUPON_ID = COUPON.ID left join COUPON_TYPE on COUPON_TYPE.ID = COUPON.COUPON_TYPE_ID");
    }

    public static void addCoupon(int couponId,JSONObject couponDetails) throws SQLException,JSONException{
        int productId = couponDetails.getInt(Constants.PRODUCT_ID);
        Double discount = couponDetails.getDouble(Constants.DISCOUNT);
        String insertQuery = "INSERT INTO PRODUCT_COUPON (COUPON_ID,PRODUCT_ID,DISCOUNT) values (?,?,?)";
        DBUtil.insertQuery(insertQuery,couponId,productId,discount);
    }

    public static void updateCoupon(int couponId,JSONObject couponDetails) throws SQLException,JSONException{
        int productId = couponDetails.getInt(Constants.PRODUCT_ID);
        Double discount = couponDetails.getDouble(Constants.DISCOUNT);
        String updateQuery = "UPDATE PRODUCT_COUPON set PRODUCT_ID=(?),DISCOUNT=(?) where COUPON_ID=(?)";
        DBUtil.insertQuery(updateQuery, productId,discount,couponId);
    }

    public static JSONObject getCouponDetails(int couponId) throws SQLException,JSONException{
        JSONArray couponDetails = DBUtil.getResultsAsJSONArray("SELECT PRODUCT_ID,DISCOUNT,COUPON_ID FROM PRODUCT_COUPON WHERE PRODUCT_COUPON.COUPON_ID="+couponId);
        return couponDetails.getJSONObject(0).put(Constants.TYPE,Constants.PRODUCT_COUPON);
    }
    
}
