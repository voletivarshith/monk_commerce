package com.monkcommerce.coupon.coupontypes;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.monkcommerce.util.Constants;
import com.monkcommerce.util.DBUtil;
import com.monkcommerce.util.Util;


public class BxGyCoupon {
    private int repetationLimit;
    private List<Integer> buyProducts;
    private List<Integer> getProducts;
    private int couponId;
    private int buyQty;
    private int getQty;
    private Map<Integer,JSONObject> allItemsInCart;
    private int buyItemsInCart = 0;
    private int getItemsInCart = 0;
    private final Map<Integer,Double> productIdVsDiscount = new HashMap<>();

    public BxGyCoupon(JSONObject coupon) {
        this.repetationLimit = coupon.getInt(Constants.REPETATION_LIMIT);
        this.buyProducts = Util.convertJSONInttoList(coupon.getJSONArray(Constants.BUY_ITEMS));
        this.getProducts = Util.convertJSONInttoList(coupon.getJSONArray(Constants.GET_ITEMS));
        this.couponId = coupon.getInt(Constants.COUPON_ID);
        this.buyQty = coupon.getInt(Constants.BUY_QTY);
        this.getQty = coupon.getInt(Constants.GET_QTY);
    }

    public void itemsInCart(Map<Integer,JSONObject> itemsInCart){
        this.allItemsInCart = itemsInCart.entrySet().stream()
            .sorted((e1, e2) -> Integer.compare(
                e2.getValue().getInt(Constants.PRICE), 
                e1.getValue().getInt(Constants.PRICE)))
            .collect(Collectors.toMap(
                Map.Entry::getKey, 
                Map.Entry::getValue, 
                (e1, e2) -> e1,
                LinkedHashMap::new
            ));
    }

    public boolean isCouponApplicable(){
        if(this.repetationLimit==0 || this.getQty==0 || this.buyQty==0){
            return false;
        }
        for(int item : this.allItemsInCart.keySet()){
            if(this.buyProducts.contains(item)){
                this.buyItemsInCart+=this.allItemsInCart.get(item).getInt(Constants.QUANTITY);
            }
            if(this.getProducts.contains(item)){
                this.getItemsInCart+=this.allItemsInCart.get(item).getInt(Constants.QUANTITY);
            }
        }
        if(this.getItemsInCart==0){
            return false;
        }
        if(this.buyItemsInCart>=this.buyQty){
            return true;
        }else{
            return false;
        }
    }

    public Map<Integer,Double> getProductIdVsDiscount(){
        return this.productIdVsDiscount;
    }

    public JSONObject getCouponApplicabilityDetails(){
        return new JSONObject().put(Constants.COUPON_ID,this.couponId).put(Constants.TYPE,Constants.BUYX_GETY_COUPON).put(Constants.DISCOUNT,this.getDiscountAmount());
    }

    public double getDiscountAmount(){
        int eligibleNoOfFreeItems = Math.min(this.repetationLimit,(int)Math.floor(this.buyItemsInCart/this.buyQty)*this.getQty);
        final int[] ctr ={0};
        final Double[] discount = {0.0};
        Map<Integer,Double> productIdVsDiscount = new HashMap<>();
        this.allItemsInCart.forEach((key, value) -> {
            if(this.getProducts.contains(key)){
                for(int i = 0;i<value.getInt(Constants.QUANTITY);i++){
                     if(ctr[0]==eligibleNoOfFreeItems){
                        break;
                    }
                    this.productIdVsDiscount.put(key, productIdVsDiscount.getOrDefault(key,0.0)+value.getDouble(Constants.PRICE));
                    ctr[0]++;
                    discount[0]+=(value.getInt(Constants.PRICE));
                }
            }
        });
        return discount[0];
    }

    public static JSONArray getAllCoupons() throws SQLException{
        JSONArray allBuyXGetYCoupons = DBUtil.getResultsAsJSONArray("SELECT COUPON_ID,REPETATION_LIMIT,BUY_QTY,COUPON.DESCRIPTION,GET_QTY,TITLE,TYPE FROM COUPON left join COUPON_TYPE on COUPON.COUPON_TYPE_ID = COUPON_TYPE.ID inner join BXGY_COUPON on BXGY_COUPON.COUPON_ID = COUPON.ID");
        Map<Integer,JSONArray> allBuyItems = getAllBuyItems();
        Map<Integer,JSONArray> allGetItems = getAllGetItems();
        for(int i = 0;i<allBuyXGetYCoupons.length();i++){
            JSONObject buyXGetYCoupon = allBuyXGetYCoupons.getJSONObject(i);
            int couponId = buyXGetYCoupon.getInt(Constants.COUPON_ID);
            buyXGetYCoupon.put(Constants.BUY_ITEMS,allBuyItems.get(couponId));
            buyXGetYCoupon.put(Constants.GET_ITEMS,allGetItems.get(couponId));
        }
        return allBuyXGetYCoupons;
    }

    public static Map<Integer,JSONArray> getAllBuyItems() throws SQLException{
        String query = "SELECT * FROM BUY_PRODUCTS_COUPON";
        JSONArray buyProducts = DBUtil.getResultsAsJSONArray(query);
        Map<Integer,JSONArray> allBuyItems = new HashMap<>();
        for(int i = 0;i<buyProducts.length();i++){
            JSONObject getProduct = buyProducts.getJSONObject(i);
            int couponId = getProduct.getInt(Constants.COUPON_ID);
            allBuyItems.putIfAbsent(couponId,new JSONArray());
            allBuyItems.get(couponId).put(getProduct.getInt(Constants.PRODUCT_ID));
        }
        return allBuyItems;
    }

    public static Map<Integer,JSONArray> getAllGetItems() throws SQLException{
        Map<Integer,JSONArray> allGetItems = new HashMap<>();
        String query = "SELECT * FROM GET_PRODUCTS_COUPON";
        JSONArray getProducts = DBUtil.getResultsAsJSONArray(query);
        for(int i = 0;i<getProducts.length();i++){
            JSONObject getProduct = getProducts.getJSONObject(i);
            int couponId = getProduct.getInt(Constants.COUPON_ID);
            allGetItems.putIfAbsent(couponId,new JSONArray());
            allGetItems.get(couponId).put(getProduct.getInt(Constants.PRODUCT_ID));
        }
        return allGetItems;
    }

    public static void addCoupon(int couponId,JSONObject couponDetails) throws SQLException,JSONException{
        JSONArray buyItems = couponDetails.optJSONArray(Constants.BUY_PRODUCTS);
        JSONArray GetItems = couponDetails.optJSONArray(Constants.GET_PRODUCTS);
        addBuyItems(couponId,buyItems);
        addGetItems(couponId,GetItems);
        int buyQty = buyItems.getJSONObject(0).getInt(Constants.QUANTITY);
        int getQty = GetItems.getJSONObject(0).getInt(Constants.QUANTITY);
        DBUtil.insertQuery("INSERT INTO BXGY_COUPON (COUPON_ID,BUY_QTY,GET_QTY,REPETATION_LIMIT) values (?,?,?,?);", couponId,buyQty,getQty,couponDetails.getInt(Constants.REPETATION_LIMIT));
    }

    private static void addBuyItems(int couponId,JSONArray buyItems) throws SQLException{
        String insertQuery = "INSERT INTO BUY_PRODUCTS_COUPON(COUPON_ID,PRODUCT_ID) values (?,?);";
        for(int i = 0;i<buyItems.length();i++){
            DBUtil.insertQuery(insertQuery, couponId,buyItems.getJSONObject(i).getInt(Constants.PRODUCT_ID));
        }
    }

    private static void addGetItems(int couponId,JSONArray GetItems) throws SQLException{
        String insertQuery = "INSERT INTO GET_PRODUCTS_COUPON(COUPON_ID,PRODUCT_ID) values (?,?);";
        for(int i = 0;i<GetItems.length();i++){
            DBUtil.insertQuery(insertQuery, couponId,GetItems.getJSONObject(i).getInt(Constants.PRODUCT_ID));
        }
    }

    public static JSONObject getCouponDetails(int couponId) throws SQLException,JSONException{
        JSONArray couponDetails = DBUtil.getResultsAsJSONArray("SELECT REPETATION_LIMIT,BUY_QTY,GET_QTY,COUPON_ID FROM BXGY_COUPON WHERE BXGY_COUPON.COUPON_ID="+couponId);
        JSONObject couponInfo = couponDetails.getJSONObject(0);
        JSONArray buyItems = DBUtil.getResultsAsJSONArray("SELECT PRODUCT_ID FROM BUY_PRODUCTS_COUPON WHERE BUY_PRODUCTS_COUPON.COUPON_ID="+couponId);
        JSONArray GetItems = DBUtil.getResultsAsJSONArray("SELECT PRODUCT_ID FROM GET_PRODUCTS_COUPON WHERE GET_PRODUCTS_COUPON.COUPON_ID="+couponId);
        JSONArray allBuyItems = new JSONArray();
        JSONArray allGetItems = new JSONArray();
        for(int i = 0;i<buyItems.length();i++){
            JSONObject item = buyItems.getJSONObject(i);
            allBuyItems.put(item.getInt(Constants.PRODUCT_ID));
        }
        for(int i = 0;i<GetItems.length();i++){
            JSONObject item = GetItems.getJSONObject(i);
            allGetItems.put(item.getInt(Constants.PRODUCT_ID));
        }
        couponInfo.put(Constants.BUY_ITEMS, allBuyItems);
        couponInfo.put(Constants.GET_ITEMS, allGetItems);
        return couponInfo.put(Constants.TYPE,Constants.BUYX_GETY_COUPON);
    }

    public static void updateCoupon(int couponId,JSONObject couponDetails) throws SQLException{
        int buyQty = couponDetails.getInt(Constants.BUY_QUANTITY);
        int getQty = couponDetails.getInt(Constants.GET_QUANTITY);
        int repetationLimit = couponDetails.getInt(Constants.REPETATION_LIMIT);
        String updateQuery = "UPDATE BXGY_COUPON set BUY_QTY=(?),GET_QTY=(?),REPETATION_LIMIT=(?) where COUPON_ID=(?)";
        DBUtil.insertQuery(updateQuery, buyQty,getQty,repetationLimit,couponId);
    }
}
