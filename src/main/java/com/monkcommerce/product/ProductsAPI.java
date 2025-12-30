package com.monkcommerce.product;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

import org.json.JSONException;
import org.json.JSONObject;

import com.monkcommerce.util.Constants;
import com.monkcommerce.util.Util;

@Path("/products")
public class ProductsAPI {
    private static final Logger LOGGER = Logger.getLogger(ProductsAPI.class.getName());
    
    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public String getAllProducts(@Context HttpServletResponse response) throws IOException{
        try{
            return Product.getAllProducts().toString();
        }catch(SQLException e){
            LOGGER.log(Level.SEVERE,"Exception Occured ",e);
            return Util.getInternalServerErrorResponse().toString();
        }

    }

    @GET
    @Path("/{product_id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String getProductDetails(@PathParam("product_id") int productId) throws IOException{
        try {
            return Product.getProductDetails(productId).toString();
        } catch (BadRequestException e) {
            return new JSONObject().put(Constants.STATUS.toLowerCase(),HttpServletResponse.SC_BAD_REQUEST).put(Constants.MESSAGE.toLowerCase(),e.getMessage()).toString();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,"Exception occured",e);
            return Util.getInternalServerErrorResponse().toString();
        }
    }

    @POST
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public String addNewProduct(@Context HttpServletRequest request) throws IOException{
        try {
            JSONObject productInfo = new JSONObject(Util.getRequestBody(request));
            Product.addProductDetails(productInfo);
            return new JSONObject().put(Constants.STATUS.toLowerCase(),HttpServletResponse.SC_OK).put(Constants.MESSAGE.toLowerCase(),"Product added successfully").toString(); 
        } catch (JSONException e) {
            return new JSONObject().put(Constants.STATUS.toLowerCase(),HttpServletResponse.SC_BAD_REQUEST).put(Constants.MESSAGE.toLowerCase(),"Invalid JSON format").toString();
        } catch (IOException e) {
            return new JSONObject().put(Constants.STATUS.toLowerCase(),HttpServletResponse.SC_BAD_REQUEST).put(Constants.MESSAGE.toLowerCase(),"Error reading request body").toString();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,"Exception occured ",e);
            return Util.getInternalServerErrorResponse().toString();
        }
    }

}
