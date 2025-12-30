package com.monkcommerce.cart;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.BadRequestException;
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

@Path("/cart")
public class CartAPI {
    private static final Logger LOGGER = Logger.getLogger(CartAPI.class.getSimpleName());
    @POST
    @Path("/applicable-coupons")
    @Produces(MediaType.APPLICATION_JSON)
    public String getAppicableCoupons(@Context HttpServletRequest request) throws IOException{
        try {
            JSONObject payLoad = new JSONObject(Util.getRequestBody(request));
            return Cart.getApplicableCoupons(payLoad).toString();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,"Exception occured ",e);
            return Util.getInternalServerErrorResponse().toString();
        } catch(JSONException e){
            return new JSONObject().put(Constants.STATUS.toLowerCase(),HttpServletResponse.SC_BAD_REQUEST).put(Constants.MESSAGE.toLowerCase(),e.getMessage()).toString();
        } catch(Exception e){
            LOGGER.log(Level.SEVERE,"Exception occured",e);
            return new JSONObject().toString();
        }
    }

    @POST
    @Path("/apply-coupon/{coupon_id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String applyCoupon(@PathParam("coupon_id") int couponId, @Context HttpServletRequest request) throws IOException{
        try {
            JSONObject payLoad = new JSONObject(Util.getRequestBody(request));
            return Cart.applyCoupon(couponId, payLoad).toString();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,"Exception occured ",e);
            return Util.getInternalServerErrorResponse().toString();
        } catch(JSONException | BadRequestException e){
            LOGGER.log(Level.SEVERE,"Exception occured ",e);
            return new JSONObject().put(Constants.STATUS.toLowerCase(),HttpServletResponse.SC_BAD_REQUEST).put(Constants.MESSAGE.toLowerCase(),e.getMessage()).toString();
        } catch(Exception e){
            LOGGER.log(Level.SEVERE,"Exception occured",e);
            return new JSONObject().toString();
        }
    }
}
