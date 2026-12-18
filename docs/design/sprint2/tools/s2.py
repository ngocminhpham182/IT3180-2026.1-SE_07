import sys, io, base64, random, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); from lib import *
import qrcode
random.seed(7)
t=login('haian'); a=login('hoangnam')
cats=UTILITY_CATEGORY_IDS
rates={"ELECTRICITY":{"providerName":"EVN Hà Nội","inputMode":"METER_READING","pricingModel":"TIERED","unitLabel":"kWh","vatRate":8,"tiers":[{"fromUnit":0,"toUnit":50,"unitPrice":1984},{"fromUnit":50,"toUnit":100,"unitPrice":2050},{"fromUnit":100,"toUnit":200,"unitPrice":2380},{"fromUnit":200,"toUnit":None,"unitPrice":2998}]},
"WATER":{"providerName":"Nước sạch Hà Nội","inputMode":"METER_READING","pricingModel":"FLAT","unitPrice":15929,"unitLabel":"m³","vatRate":5},
"PARKING_MOTORBIKE":{"providerName":"BQL BlueMoon","inputMode":"QUANTITY","pricingModel":"FLAT","unitPrice":120000,"unitLabel":"xe","vatRate":0},
"PARKING_CAR":{"providerName":"BQL BlueMoon","inputMode":"QUANTITY","pricingModel":"FLAT","unitPrice":1200000,"unitLabel":"xe","vatRate":0},
"INTERNET":{"providerName":"FPT Telecom","inputMode":"FIXED_AMOUNT","pricingModel":"FLAT","unitLabel":"tháng","vatRate":0}}
for st,b in rates.items():
    b.update({"feeCategoryId":cats[st],"isActive":True}); r=call("PUT","/utility-rates/"+st,b,tok=t); print(st,"ok" if "data" in r else "")
img=qrcode.make("00020101021138570010A00000072701270006970436011304510001234560208QRIBFTTA53037045802VN6304BM01"); buf=io.BytesIO(); img.save(buf,format="PNG")
r=call("PUT","/payment-settings/bank-transfer",{"bankCode":"VCB","bankName":"Vietcombank – CN Hai Bà Trưng","accountNumber":"0451000123456","accountHolder":"BAN QUAN TRI CHUNG CU BLUEMOON","qrImageUrl":"data:image/png;base64,"+base64.b64encode(buf.getvalue()).decode()},tok=t); print("bank", r.get("message"))
