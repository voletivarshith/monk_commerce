package com.monkcommerce.coupon.coupontypes;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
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

@Path("/coupontype")
public class CouponTypeAPI {
    private static final Logger LOGGER = Logger.getLogger(CouponTypeAPI.class.getSimpleName());
    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public String getAllCouponTypes(){
        try {
            return CouponType.getAllCouponTypes().toString();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE,"Excepiton occured ",e);
            return Util.getInternalServerErrorResponse().toString();
        }
    }

    @GET
    @Path("/{coupon_type_id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String getCouponType(@PathParam("coupon_type_id") int couponTypeId){
        try {
            return CouponType.getCouponDetails(couponTypeId).toString();
        } catch(NullPointerException e){
            return new JSONObject().put(Constants.STATUS.toLowerCase(),HttpServletResponse.SC_NOT_FOUND).put(Constants.MESSAGE.toLowerCase(),"Coupon Type not found").toString();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,"Exception occured",e);
            return Util.getInternalServerErrorResponse().toString();
        }
    }

    @POST
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public String addCouponType(@Context HttpServletRequest request){
        try {
            JSONObject payLoad = new JSONObject(Util.getRequestBody(request));
            CouponType.addCouponType(payLoad);
            return new JSONObject().put(Constants.STATUS, "Coupon Type saved to DB").toString();
        } catch (JSONException e) {
            return new JSONObject().put(Constants.STATUS.toLowerCase(),HttpServletResponse.SC_BAD_REQUEST).put(Constants.MESSAGE.toLowerCase(),"COUPON_TYPE,COUPON_NAME,DESCRIPTION required fields").toString();
        } catch (IOException e) {
            return new JSONObject().put(Constants.STATUS.toLowerCase(),HttpServletResponse.SC_BAD_REQUEST).put(Constants.MESSAGE.toLowerCase(),"Error reading request body").toString();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,"Exception occured ",e);
            return Util.getInternalServerErrorResponse().toString();
        }
    }
}
