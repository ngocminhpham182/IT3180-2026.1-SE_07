import sys, random, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); from lib import *
random.seed(9)
t=login('haian'); a=login('hoangnam')
# campaigns
c1=call("POST","/donation-campaigns",{"code":"VD_YAGI_2026","title":"Ủng hộ đồng bào bị ảnh hưởng bão Yagi","description":"Quyên góp hỗ trợ đồng bào các tỉnh phía Bắc bị thiệt hại do bão số 3.","targetAmount":50000000,"startDate":"2026-09-15","endDate":"2026-10-31"},tok=t)
c2=call("POST","/donation-campaigns",{"code":"VD_TET_2027","title":"Tết ấm cho trẻ em vùng cao 2027","description":"Gây quỹ mua áo ấm, sách vở và quà Tết cho học sinh điểm trường Lũng Cú, Hà Giang.","targetAmount":80000000,"startDate":"2026-12-01","endDate":"2027-01-20"},tok=t)
c3=call("POST","/donation-campaigns",{"code":"VD_NGHEO_2026","title":"Quỹ vì người nghèo phường năm 2026","description":"Đóng góp theo vận động của UBND phường.","targetAmount":30000000,"startDate":"2026-11-01","endDate":"2026-12-31"},tok=t)
ids=[c.get("data",{}).get("id") for c in (c1,c2,c3)]; print("campaigns",ids)
hs=[h for h in call('GET','/households?size=50',tok=t)['data']['content'] if h['status']=='ACTIVE']
for cid,frac,pre,days,(lo,hi) in ((ids[0],0.85,"2026-10-",(1,30),(5,40)),(ids[1],0.5,"2026-12-",(2,17),(3,30)),(ids[2],0.6,"2026-11-",(5,28),(2,15))):
    for h in hs:
        if random.random()<frac:
            call("POST",f"/donation-campaigns/{cid}/donations",{"householdId":h['id'],"donorName":h['headName'],"amount":random.randint(lo,hi)*100000,"donationDate":f"{pre}{random.randint(*days):02d}","note":random.choice(["","Gia đình ủng hộ","Thay mặt cả hộ"])},tok=a)
    call("POST",f"/donation-campaigns/{ids[0]}/donations",{"donorName":"Khách thuê Kiot-01 (vãng lai)","amount":2000000,"donationDate":"2026-10-20","note":"Ủng hộ ẩn danh"},tok=a)
print(call("PATCH",f"/donation-campaigns/{ids[0]}/status",{"status":"CLOSED"},tok=t).get("message"))
open(seed_path('camps'),'w').write(" ".join(map(str,ids)))
