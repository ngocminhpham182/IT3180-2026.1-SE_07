import sys, random, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); from lib import *
random.seed(11)
t=login('haian'); a=login('hoangnam')
call("PATCH",f"/fee-categories/{INACTIVE_FEE_CATEGORY_ID}/status",{"active":False},tok=a)
hs=[h for h in call('GET','/households?size=50',tok=t)['data']['content'] if h['status']=='ACTIVE']
def period(code,name,s,e):
    r=call("POST","/billing-periods",{"code":code,"name":name,"startDate":s,"endDate":e},tok=a); return r["data"]["id"]
p10=period("PERIOD-202610","Kỳ thu phí tháng 10/2026","2026-10-01","2026-10-31")
p11=EXISTING_PERIOD_ID
p12=period("PERIOD-202612","Kỳ thu phí tháng 12/2026","2026-12-01","2026-12-31")
meters={h['id']:(random.randint(1200,5000), random.randint(80,400)) for h in hs}
for pid,k in ((p10,0),(p11,1),(p12,2)):
    el=[];wa=[];mo=[];car=[];net=[]
    for h in hs:
        e0,w0=meters[h['id']]; e0+=k*180; w0+=k*14
        el.append({"householdId":h['id'],"previousIndex":e0,"currentIndex":e0+random.randint(90,320),"providerReference":f"EVN-{h['householdCode']}-{10+k}"})
        wa.append({"householdId":h['id'],"previousIndex":w0,"currentIndex":w0+random.randint(8,22)})
        mo.append({"householdId":h['id'],"quantity":random.choice([1,2,2,3])})
        if h['area']>=85: car.append({"householdId":h['id'],"quantity":1})
        net.append({"householdId":h['id'],"amount":random.choice([180000,220000,250000])})
    for st,items in (("ELECTRICITY",el),("WATER",wa),("PARKING_MOTORBIKE",mo),("PARKING_CAR",car),("INTERNET",net)):
        r=call("PUT",f"/billing-periods/{pid}/utility-charges",{"serviceType":st,"items":items},tok=a); print(pid,st,r.get("message"))
    r=call("POST",f"/billing-periods/{pid}/generate",tok=a); print("gen",pid,r.get("message"))
print(p10,p11,p12)
open(seed_path('periods'),'w').write(f"{p10} {p11} {p12}")
