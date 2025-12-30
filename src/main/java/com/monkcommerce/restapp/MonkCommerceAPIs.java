package com.monkcommerce.restapp;

import java.util.HashSet;
import java.util.Set;

import javax.ws.rs.core.Application;

import com.monkcommerce.cart.CartAPI;
import com.monkcommerce.coupon.CouponAPI;
import com.monkcommerce.coupon.coupontypes.CouponTypeAPI;
import com.monkcommerce.product.ProductsAPI;

public class MonkCommerceAPIs extends Application{
    @Override
    	public Set<Class<?>> getClasses() {
            Set<Class<?>> resources = new HashSet<Class<?>>();
            resources.add(ProductsAPI.class);
            resources.add(CouponTypeAPI.class);
            resources.add(CouponAPI.class);
            resources.add(CartAPI.class);
            return resources;
        }
    
}
