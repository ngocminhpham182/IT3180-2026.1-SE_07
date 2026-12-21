import sys, random, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); from lib import *
from collections import defaultdict
random.seed(3)
a=login('hoangnam')
p10,p11,p12=read_periods()
def versions(hid,pid):
    # expectedVersion of each receivable, read from the debt-detail API (replaces the old versions.txt)
    d=call('GET',f'/households/{hid}/debt-details?billingPeriodId={pid}',tok=a).get('data') or {}
    return {it['receivableId']:it['version'] for it in d.get('items',[])}
plan={p10:(0.9,0.05,"2026-10-"),p11:(0.55,0.2,"2026-11-"),p12:(0.2,0.1,"2026-12-")}
notes=["Chủ hộ nộp tại quầy","Người nhà nộp hộ","Nộp tiền mặt tại văn phòng BQL",""]
for pid,(full,part,pre) in plan.items():
    rs=[r for pg in (1,2) for r in call('GET',f'/billing-periods/{pid}/receivables?size=100&page={pg}',tok=a)['data']['content']]
    by=defaultdict(list)
    for r in rs: by[r['householdId']].append(r)
    n=0
    for hid,items in by.items():
        x=random.random()
        if x<full: sel=[(r,r['outstanding']) for r in items]
        elif x<full+part: sel=[(r,r['outstanding']) for r in items if r['feeCode'] in ('PHI_QLCC','FEE-DV','TH_DIEN')]
        else: continue
        sel=[(r,v) for r,v in sel if v>0]
        if not sel: continue
        day=random.randint(3,16) if pid!=p12 else random.randint(5,17)
        V=versions(hid,pid)
        res=call('POST','/payments/cash',{"householdId":hid,"paymentDate":f"{pre}{day:02d}","note":random.choice(notes),"items":[{"receivableId":r['id'],"amount":v,"expectedVersion":int(V[r['id']])} for r,v in sel]},tok=a)
        if 'data' in res: n+=1
    print(pid,"paid households",n,"/",len(by))
