#!/usr/bin/env python3
"""Import PocketBase collections from pb_schema.json using superuser credentials."""
import json
import os
import sys
import urllib.error
import urllib.request

base_url = os.environ.get("PB_URL", "http://127.0.0.1:8090").rstrip("/")
email = os.environ.get("PB_ADMIN_EMAIL")
admin_password = os.environ.get("PB_ADMIN_PASSWORD")
if not email or not admin_password:
    sys.exit("Set PB_ADMIN_EMAIL and PB_ADMIN_PASSWORD environment variables first.")

def post(path, payload, auth_token=None):
    headers = {"Content-Type": "application/json"}
    if auth_token:
        headers["Authorization"] = auth_token
    request = urllib.request.Request(base_url + path, data=json.dumps(payload).encode(), headers=headers, method="POST")
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            return json.load(response)
    except urllib.error.HTTPError as error:
        sys.exit(f"PocketBase returned HTTP {error.code}: {error.read().decode(errors='replace')}")

auth = post("/api/collections/_superusers/auth-with-password", {"identity": email, "password": admin_password})
schema_file = os.path.join(os.path.dirname(__file__), "pb_schema.json")
with open(schema_file, encoding="utf-8") as source:
    schema = json.load(source)
result = post("/api/collections/import", schema, auth["token"])
print("Collections imported:", ", ".join(item["name"] for item in schema["collections"]))
print(json.dumps(result, ensure_ascii=False))
