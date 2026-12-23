import sys, random, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); from lib import *
random.seed(5)
a=login('hoangnam')
p10,p11,p12=read_periods()
def charges(pid,st):
    d=call("GET",f"/billing-periods/{pid}/utility-charges?serviceType={st}&size=100",tok=a)["data"]
    return d["charges"]["content"]
c=charges(p10,"ELECTRICITY"); print(list(c[0].keys()))
for prev,pid in ((p10,p11),(p11,p12)):
    for st,lo,hi in (("ELECTRICITY",90,320),("WATER",8,22)):
        items=[{"householdId":x["householdId"],"previousIndex":x["currentIndex"],"currentIndex":float(x["currentIndex"])+random.randint(lo,hi)} for x in charges(prev,st)]
        r=call("PUT",f"/billing-periods/{pid}/utility-charges",{"serviceType":st,"items":items},tok=a); print(pid,st,r.get("message"))
