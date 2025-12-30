package com.monkcommerce.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.json.JSONObject;

public class Util {
    public static void isNullOrEmpty(Object obj) throws NullPointerException{
        if(obj==null){
            throw new NullPointerException("Empty Object");
        }
    }

    public static String getRequestBody(HttpServletRequest request) throws IOException{
        StringBuilder requestBody = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(request.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                requestBody.append(line);
            }
        }catch(IOException e){
            throw new IOException(e.getMessage());
        }
        return requestBody.toString();
    }

    public static JSONObject getInternalServerErrorResponse(){
        return new JSONObject().put(Constants.STATUS.toLowerCase(),500).put(Constants.MESSAGE.toLowerCase(),Constants.INTERNAL_SERVER_ERROR);
    }

    public static JSONArray concatJSONArrays(JSONArray ... arr){
        JSONArray array = new JSONArray();
        for(JSONArray arr1 : arr){
            for(Object obj : arr1){
                array.put(obj);
            }
        }
        return array;
    }

    public static List<Integer> convertJSONInttoList(JSONArray items){
        List<Integer> listItems = new ArrayList<>();
        for(Object obj : items){
            listItems.add(Integer.parseInt(obj.toString()));
        }
        return listItems;
    }
}
