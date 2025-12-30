# Monk Commerce Coupon Management API

## Implemented TestCases

### Cart Coupon
Overall cart value discount.\
Only if the order value is greater than or equal to the coupon threshold value then only cart coupon applies.\
Cart coupon with Threshold - 200 Discount 10%\
If the cart value is 199 then the API response is `Coupon not applicable`\
If the cart value is 200 then the response will get the discount information.

### Product Coupon
Product specific discount.\
Only applicable if product is present in the cart.\
Eg : Consider a coupon Product ID 4 Discount 10%\
If the cart is having the product then the respone will get the discount information.\
If the cart doesn't have the product ID 4 then the API response is `Coupon not appliclable`.\


### BuyXGetY Coupon
Buy X number of items and Get Y number of items free.\
Cart should have atleast X items and also that items should be present in Buy items for a coupon and also cart should have atleast 1 item that is present in the get items for a coupon.\
#### Test cases
- Coupon not applicable cases
    - Buy 2 Get 0 Repetation limit 1.
    - Buy 2 Get 1 Repetation limit 0.
    - Buy 0 Get 1 Repetation limit 1.
    - If the items present in the cart are not present in get array.
    - If the buy items in the cart are less than the X value.
- Valid cases
```
Coupon 13
{
        "REPETATION_LIMIT": 2,
        "BUY_QTY": 2,
        "DESCRIPTION": "Buy 2 Get 1 Free",
        "GET_QTY": 1,
        "Get_items": [
            6,
            7
        ],
        "TITLE": "Buy X Get Y",
        "COUPON_ID": 13,
        "TYPE": "BxGy",
        "Buy_items": [
            3,
            4
        ]
    }
apply coupon 13 :
{
    "ITEMS": [
        {
            "PRODUCT_ID": 3,
            "QUANTITY": 6,
            "PRICE": 50
        },
        {
            "PRODUCT_ID": 6,
            "QUANTITY": 8,
            "PRICE": 30
        },
        {
            "PRODUCT_ID": 4,
            "QUANTITY": 2,
            "PRICE": 25
        }
    ]
}
Output :
{
    "total_discount": 60,
    "total_price": 590,
    "final_price": 530,
    "ITEMS": [
        {
            "total_discount": 0,
            "PRICE": 50,
            "QUANTITY": 6,
            "PRODUCT_ID": 3
        },
        {
            "total_discount": 60,//8 Products from Buy items list 8 Products from get item list max repetation 2 so 2*30(get item)
            "PRICE": 30,
            "QUANTITY": 8,
            "PRODUCT_ID": 6
        },
        {
            "total_discount": 0,
            "PRICE": 25,
            "QUANTITY": 2,
            "PRODUCT_ID": 4
        }
    ]
}
if Repetation is 4 buy_quantity is 2 and Get quantity is 2 then total_discount : 240 for 8 buy Products 8 get free.
If Repetation is 4 buy_quantity is 3 and Get quantity is 1 then total discount : 60 for 8 buy products only 2 get products free. 
If repetation is 1 buy_quantity is 1 and get quantity is 1 then total discount : 30 for 8 buy products 8 get free but coupon can be applied only 1 time.
```
```
Apply coupon 13 :
Cart :
{
    "ITEMS": [
        {
            "PRODUCT_ID": 3,
            "QUANTITY": 6,
            "PRICE": 50
        },
        {
            "PRODUCT_ID": 6,
            "QUANTITY": 8,
            "PRICE": 30
        },
        {
            "PRODUCT_ID": 4,
            "QUANTITY": 2,
            "PRICE": 25
        },
        {
            "PRODUCT_ID": 7,
            "QUANTITY": 3,
            "PRICE": 50
        }
    ]
}
Response : 
{
    "total_discount": 180,
    "total_price": 740,
    "final_price": 560,
    "ITEMS": [
        {
            "total_discount": 0,
            "PRICE": 50,
            "QUANTITY": 6,
            "PRODUCT_ID": 3
        },
        {
            "total_discount": 30,
            "PRICE": 30,
            "QUANTITY": 8,
            "PRODUCT_ID": 6
        },
        {
            "total_discount": 0,
            "PRICE": 25,
            "QUANTITY": 2,
            "PRODUCT_ID": 4
        },
        {
            "total_discount": 150,
            "PRICE": 50,
            "QUANTITY": 3,
            "PRODUCT_ID": 7
        }
    ]
}
Buy 2 Get 1 repetation limit 4 free 8 from buy item and 4 items free
Above case 6 and 7 are get products 7 is costlier so that is choosen first and next 6 is choosen.
```
### Unimplemented case
- If the item(s) in the cart are present in both the buy array and get array then for both X and Y it counts. Either one should be considered. The API fails.
```
Get Coupon 14:
 {
        "REPETATION_LIMIT": 100,
        "BUY_QTY": 2,
        "DESCRIPTION": "Buy 2 Get 2 Free",
        "GET_QTY": 2,
        "Get_items": [
            3,
            7
        ],
        "TITLE": "Buy X Get Y",
        "COUPON_ID": 14,
        "TYPE": "BxGy",
        "Buy_items": [
            3,
            4
        ]
    }
apply coupon 14:
{
    "ITEMS": [
        {
            "PRODUCT_ID": 3,
            "QUANTITY": 20,
            "PRICE": 50
        }
    ]
}
Response : 
{
    "total_discount": 1000,
    "total_price": 1000,
    "final_price": 0,
    "ITEMS": [
        {
            "total_discount": 1000,
            "PRICE": 50,
            "QUANTITY": 20,
            "PRODUCT_ID": 3
        }
    ]
}
Here the count is X is 20 Y is also 20 and the repetation limit is more than 20 so the final_price is 0.
```
## Limitations :
- Because of time constraint the following are not implemented.\
    - Not used any caching mechanism(except in coupontype module).
    - Not provided any script file to run this application(Thought of writing a shell script to install maven and running the application).
    - Instead of deploying the war file in the tomcat server i am using org.codehaus.cargo module.
    - Multiple DB calls(4 calls) for same API can be avoided using caching.
    - Not handeled wrong user inputs(Eg Repetation limit for BxGy coupon as -ve number,discount passing as -ve value....).
    - Even if the Http status code is 4** or 5** sending the status code as 200 but with approriate message.
    - Configuration properties hardcoded in code.

### Assumptions :
- If the user has not passed any essential values then sending bad request in response.