package com.monkcommerce.product;

import java.sql.SQLException;

import javax.ws.rs.BadRequestException;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.monkcommerce.util.Constants;
import com.monkcommerce.util.DBUtil;

public class Product {

    public static JSONArray getAllProducts() throws SQLException{
        JSONArray allProducts = DBUtil.getResultsAsJSONArray("SELECT * FROM PRODUCT");
        return allProducts;
    }

    public static JSONObject getProductDetails(int productId) throws SQLException,BadRequestException{
        String query = "SELECT * FROM PRODUCT WHERE ID ="+productId;
        JSONArray productDetails = DBUtil.getResultsAsJSONArray(query);
        if(productDetails.length()==0){
            throw new BadRequestException("Product details not found");
        }
        return productDetails.getJSONObject(0);
    }

    public static void addProductDetails(JSONObject productInfo) throws SQLException,JSONException{
        String productName = productInfo.getString(Constants.NAME);
        Double price = productInfo.getDouble(Constants.PRICE);
        String insertProductQuery = "INSERT INTO PRODUCT (NAME,PRICE) VALUES (?,?)";
        DBUtil.insertQuery(insertProductQuery, productName,price);
    }
}
