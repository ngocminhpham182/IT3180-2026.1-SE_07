"""Shared helpers for the Sprint 2 seed scripts (s2..s9).

Configuration comes from environment variables, nothing is hardcoded:
  DEMO_PASSWORD      password of the demo accounts (required; same value as DEMO_PASSWORD in .env)
  BLUEMOON_API_URL   backend base URL, default http://127.0.0.1:8080
  SEED_DIR           where scripts exchange state (period ids, campaign ids), default tools/.seed
  BM_UTILITY_CATEGORY_IDS  JSON map serviceType -> fee category id, default below
  BM_INACTIVE_FEE_CATEGORY_ID  fee category that s3 deactivates, default 5
  BM_EXISTING_PERIOD_ID      period that already exists in bluemoon.backup (11/2026), default 1
The default ids match backend/bluemoon.backup plus the five utility fee categories
created before s2 (see README.md in this folder).
"""
import json, os, sys, urllib.error, urllib.request

B = os.environ.get("BLUEMOON_API_URL", "http://127.0.0.1:8080").rstrip("/")
PASSWORD = os.environ.get("DEMO_PASSWORD")
if not PASSWORD:
    sys.exit("Set DEMO_PASSWORD (the demo account password from your .env) before running the seed scripts.")
SEED_DIR = os.environ.get("SEED_DIR", os.path.join(os.path.dirname(os.path.abspath(__file__)), ".seed"))
os.makedirs(SEED_DIR, exist_ok=True)

UTILITY_CATEGORY_IDS = json.loads(os.environ.get(
    "BM_UTILITY_CATEGORY_IDS",
    '{"ELECTRICITY": 9, "WATER": 10, "PARKING_MOTORBIKE": 11, "PARKING_CAR": 12, "INTERNET": 13}'))
INACTIVE_FEE_CATEGORY_ID = int(os.environ.get("BM_INACTIVE_FEE_CATEGORY_ID", "5"))
EXISTING_PERIOD_ID = int(os.environ.get("BM_EXISTING_PERIOD_ID", "1"))


def seed_path(name):
    return os.path.join(SEED_DIR, name)


def read_periods():
    """Period ids (10/2026, 11/2026, 12/2026) written by s3.py."""
    with open(seed_path("periods")) as f:
        return tuple(int(x) for x in f.read().split())


def login(u):
    r = call("POST", "/auth/login", {"username": u, "password": PASSWORD})
    return r["data"]["accessToken"]


def call(m, p, body=None, tok=None, ok=True):
    req = urllib.request.Request(
        B + p, method=m,
        data=json.dumps(body).encode() if body is not None else None,
        headers={"content-type": "application/json", **({"authorization": "Bearer " + tok} if tok else {})})
    try:
        with urllib.request.urlopen(req) as r:
            return json.loads(r.read() or b'{}')
    except urllib.error.HTTPError as e:
        t = e.read().decode()[:600]
        print("ERR", m, p, e.code, t)
        return {"error": t}
