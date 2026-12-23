import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); from lib import *
t=login('haian')
fb=[("tranbinh","COMPLAINT","ELEVATOR",None,"Thang máy số 2 thường xuyên dừng sai tầng","Từ đầu tháng 12 thang máy số 2 khu A hay dừng lệch tầng khoảng 5 cm, buổi tối còn kêu to. Đề nghị BQL kiểm tra sớm vì nhà có người già."),
("tranbinh","SERVICE_RATING","CLEANING",5,"Vệ sinh hành lang tầng 18 rất sạch","Cảm ơn tổ vệ sinh đã dọn dẹp hành lang và phòng rác rất sạch sẽ trong tháng này."),
("dungbui","SUGGESTION","PARKING",None,"Đề xuất thêm chỗ sạc xe máy điện","Số lượng xe máy điện trong hầm tăng nhiều, đề nghị BQL bố trí khu sạc riêng có thiết bị chống cháy."),
("vandung","COMPLAINT","SECURITY",None,"Người lạ ra vào sảnh B buổi tối","Khoảng 22h các ngày gần đây có người giao hàng đi thẳng lên tầng mà không đăng ký với lễ tân."),
("phgia","SERVICE_RATING","RECEPTION",4,"Lễ tân hỗ trợ nhiệt tình","Lễ tân ca sáng hướng dẫn thủ tục đăng ký tạm trú cho người nhà rất chu đáo."),
("vanan","COMPLAINT","FEE_BILLING",None,"Tiền nước tháng 11 cao bất thường","Chỉ số nước tháng 11 của hộ P.1204 tăng gấp đôi so với tháng trước trong khi gia đình đi vắng một tuần. Đề nghị kiểm tra lại đồng hồ."),
("qvinh","SERVICE_RATING","ELECTRICITY_WATER",3,"Sửa chữa điện còn chậm","Báo hỏng đèn hành lang từ thứ Hai nhưng đến thứ Năm mới có người xử lý."),
("dungbui","SUGGESTION","OTHER",None,"Tổ chức ngày hội Tết cho trẻ em","Gợi ý BQT tổ chức ngày hội gói bánh chưng cho các cháu nhỏ trong tòa nhà dịp Tết.")]
ids=[]
for u,ty,cat,rate,title,content in fb:
    r=call("POST","/me/feedbacks",{"feedbackType":ty,"category":cat,"rating":rate,"title":title,"content":content,"attachmentUrls":[]},tok=login(u)); ids.append(r.get("data",{}).get("id")); print(u, r.get("message"))
resp={0:("Ban quản trị đã liên hệ đơn vị bảo trì Thang máy Thái Bình, lịch kiểm tra 9h00 ngày 19/12. Chúng tôi sẽ cập nhật kết quả.","IN_PROGRESS"),
1:("Cảm ơn chị đã ghi nhận. BQT sẽ chuyển lời khen tới tổ vệ sinh.","RESOLVED"),
5:("Kỹ thuật đã kiểm tra, đồng hồ nước P.1204 bị rò ở van sau đồng hồ. Đã thay van và điều chỉnh hóa đơn tháng 11.","RESOLVED"),
3:("Đã yêu cầu bảo vệ ca tối kiểm soát chặt khách vào sảnh B từ 18/12.","IN_PROGRESS"),
7:("Đề xuất trùng với kế hoạch hiện tại, BQT ghi nhận nhưng chưa thể bố trí ngân sách năm nay.","REJECTED")}
for i,(c,s) in resp.items():
    if ids[i]: print(call("POST",f"/feedbacks/{ids[i]}/responses",{"content":c,"isInternal":False,"newStatus":s},tok=t).get("message"))
if ids[0]: call("POST",f"/feedbacks/{ids[0]}/responses",{"content":"Đã báo nhà thầu, chờ báo giá thay cáp.","isInternal":True},tok=t)
