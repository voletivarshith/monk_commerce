package com.monkcommerce.cart;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import javax.ws.rs.BadRequestException;

import org.json.JSONArray;
import org.json.JSONObject;

import com.monkcommerce.coupon.Coupon;
import com.monkcommerce.coupon.coupontypes.BxGyCoupon;
import com.monkcommerce.coupon.coupontypes.CartCoupon;
import com.monkcommerce.coupon.coupontypes.ProductCoupon;
import com.monkcommerce.util.Constants;

public class Cart {
    public static JSONObject getApplicableCoupons(JSONObject payLoad) throws SQLException{
        Double cartValue = getCartValue(payLoad);
        JSONArray allCoupons = Coupon.getAllCoupons();
        JSONArray applicableCoupons = new JSONArray();
        Map<Integer,JSONObject> productVsInfo = getProductIdVsInfo(payLoad);
        for(int i = 0;i<allCoupons.length();i++){
            JSONObject coupon = allCoupons.getJSONObject(i);
            String couponType = coupon.getString(Constants.TYPE);
            if(couponType.equals(Constants.CART_COUPON)){
                CartCoupon cc = new CartCoupon(coupon);
                cc.setCartValue(cartValue);
                if(cc.isCouponApplicable()){
                    applicableCoupons.put(cc.getCouponApplicabilityDetails());
                }
            }else if(couponType.equals(Constants.PRODUCT_COUPON)){
                ProductCoupon pc = new ProductCoupon(coupon);
                if(productVsInfo.getOrDefault(pc.getProductId(),null)!=null){
                    JSONObject productInfo = productVsInfo.get(pc.getProductId());
                    pc.setProductValue(productInfo.getDouble(Constants.PRICE)*productInfo.getDouble(Constants.QUANTITY));
                    applicableCoupons.put(pc.getCouponApplicabilityDetails());
                }
            }else if(couponType.equals(Constants.BUYX_GETY_COUPON)){
                BxGyCoupon bxGy = new BxGyCoupon(coupon);
                bxGy.itemsInCart(productVsInfo);
                if(bxGy.isCouponApplicable()){
                    applicableCoupons.put(bxGy.getCouponApplicabilityDetails());
                }
            }
        }
        return new JSONObject().put(Constants.APPLICABLE_COUPONS,applicableCoupons);
    }

    private static Map<Integer,JSONObject> getProductIdVsInfo(JSONObject payLoad){
        JSONArray cartItems = payLoad.getJSONArray(Constants.ITEMS);
        Map<Integer,JSONObject> productIdVsInfo = new HashMap<>();
        for(int i = 0;i<cartItems.length();i++){
            productIdVsInfo.put(cartItems.getJSONObject(i).getInt(Constants.PRODUCT_ID),(JSONObject)cartItems.getJSONObject(i));
        }
        return productIdVsInfo;
    }

    private static Double getCartValue(JSONObject payLoad){
        JSONArray cartItems = payLoad.getJSONArray(Constants.ITEMS);
        Double cartValue = 0.0;
        for(int i = 0;i<cartItems.length();i++){
            JSONObject item = cartItems.getJSONObject(i);
            Double price = item.getDouble(Constants.PRICE);
            Integer quantity = item.getInt(Constants.QUANTITY);
            cartValue += (price*quantity);
        }
        return cartValue;
    }

    public static JSONObject applyCoupon(int couponId,JSONObject payLoad) throws BadRequestException, SQLException{
        Double cartValue = getCartValue(payLoad);
        JSONObject couponDetails = Coupon.getCouponDetails(couponId);
        Map<Integer,JSONObject> productVsInfo = getProductIdVsInfo(payLoad);
        String couponType = couponDetails.getString(Constants.TYPE);
        Double discount = 0.0;
        if(couponType.equals(Constants.CART_COUPON)){
            CartCoupon cc = new CartCoupon(couponDetails);
            cc.setCartValue(cartValue);
            if(cc.isCouponApplicable()){
                discount = cc.getDiscountAmount();
            }else{
                throw new BadRequestException("Coupon not applicable");
            }
        }else if(couponType.equals(Constants.PRODUCT_COUPON)){
                ProductCoupon pc = new ProductCoupon(couponDetails);
                if(productVsInfo.getOrDefault(pc.getProductId(),null)!=null){
                    JSONObject productInfo = productVsInfo.get(pc.getProductId());
                    pc.setProductValue(productInfo.getDouble(Constants.PRICE)*productInfo.getDouble(Constants.QUANTITY));
                    discount = pc.getDiscount();
                    for(Object obj : payLoad.getJSONArray(Constants.ITEMS)){
                        JSONObject item = (JSONObject)obj;
                        if(item.getInt(Constants.PRODUCT_ID) == pc.getProductId()){
                            item.put("total_discount",discount);
                        }else{
                            item.put("total_discount",0);
                        }
                    }
                }else{
                    throw new BadRequestException("Coupon not applicable");
                }
        }else if(couponType.equals(Constants.BUYX_GETY_COUPON)){
            BxGyCoupon bxGy = new BxGyCoupon(couponDetails);
            bxGy.itemsInCart(productVsInfo);
            if(bxGy.isCouponApplicable()){
                discount = bxGy.getDiscountAmount();
                Map<Integer,Double> productIdVsDiscount = bxGy.getProductIdVsDiscount();
                for(Object obj : payLoad.getJSONArray(Constants.ITEMS)){
                    JSONObject item = (JSONObject)obj;
                    if(productIdVsDiscount.getOrDefault(item.getInt(Constants.PRODUCT_ID),0.0)>0){
                        item.put("total_discount",productIdVsDiscount.get(item.getInt(Constants.PRODUCT_ID)));
                    }else{
                        item.put("total_discount",0);
                    }
                }
            }else{
                throw new BadRequestException("Coupon not applicable");
            }
        }
        payLoad.put("total_price",cartValue);
        payLoad.put("total_discount",discount);
        payLoad.put("final_price",cartValue-discount);
        return payLoad;
    }
}
