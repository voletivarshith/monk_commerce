package com.monkcommerce.coupon;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

import org.json.JSONException;
import org.json.JSONObject;

import com.monkcommerce.util.Constants;
import com.monkcommerce.util.Util;

@Path("/coupons")
public class CouponAPI {
    public static final Logger LOGGER = Logger.getLogger(CouponAPI.class.getName());
    
    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public String getAllCoupons() {
        try {
            return Coupon.getAllCoupons().toString();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,"Exception occured",e);
            return Util.getInternalServerErrorResponse().toString();
        }
    }

    @GET
    @Path("/{coupon_id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String getCoupon(@PathParam("coupon_id") int couponId) {
        try {
            return  Coupon.getCouponDetails(couponId).toString();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,"Exception occured",e);
            return Util.getInternalServerErrorResponse().toString();
        } catch(BadRequestException e){
            return new JSONObject().put(Constants.STATUS.toLowerCase(),HttpServletResponse.SC_BAD_REQUEST).put(Constants.MESSAGE.toLowerCase(),e.getMessage()).toString();
        }
    }

    @POST
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public String addCoupon(@Context HttpServletRequest request) throws IOException {
        try {
            JSONObject couponInfo = new JSONObject(Util.getRequestBody(request));
            Coupon.addCoupon(couponInfo);
            return new JSONObject().put(Constants.STATUS, "Coupon added successfully").toString();
        } catch (JSONException e) {
            return new JSONObject().put(Constants.STATUS.toLowerCase(),HttpServletResponse.SC_BAD_REQUEST).put(Constants.MESSAGE.toLowerCase(),e.getMessage()).toString();
        } catch(SQLException e){
            LOGGER.log(Level.SEVERE,"Exception occured",e);
            return Util.getInternalServerErrorResponse().toString();
        } catch(BadRequestException | NullPointerException e){
            return new JSONObject().put(Constants.STATUS.toLowerCase(),HttpServletResponse.SC_BAD_REQUEST).put(Constants.MESSAGE.toLowerCase(),e.getMessage()).toString();
        }
    }

    @PUT
    @Path("/{coupon_id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String updateCoupon(@PathParam("coupon_id") int couponId,@Context HttpServletRequest request) throws IOException {
        try {
            Coupon.updateCoupon(couponId, new JSONObject(Util.getRequestBody(request)));
            return new JSONObject().put(Constants.STATUS, "Coupon updated successfully").toString();
        } catch (JSONException | IOException e) {
            return new JSONObject().put(Constants.STATUS.toLowerCase(),HttpServletResponse.SC_BAD_REQUEST).put(Constants.MESSAGE.toLowerCase(),e.getMessage()).toString();
        } catch(SQLException e){
            return Util.getInternalServerErrorResponse().toString();
        }
    }

    @DELETE
    @Path("/{coupon_id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String deleteCoupon(@PathParam("coupon_id") int couponId) {
        try {
            Coupon.deleteCoupon(couponId);
            return new JSONObject().put(Constants.STATUS, "Coupon deleted successfully").toString();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,"Exception occured",e);
            return Util.getInternalServerErrorResponse().toString();
        } catch(BadRequestException e){
            return new JSONObject().put(Constants.STATUS.toLowerCase(),HttpServletResponse.SC_BAD_REQUEST).put(Constants.MESSAGE.toLowerCase(),e.getMessage()).toString();
        }
    }    
}

