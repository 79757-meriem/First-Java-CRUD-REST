#!/usr/bin/env bash

BASE="${BASE:-http://localhost:8080}"
PASS=0
FAIL=0

run() {
    local name="$1" expected="$2" method="$3" path="$4" body="$5"
    echo "=================================================="
    echo "$name"
    echo "$method $path"
    if [ -n "$body" ]; then
        echo "Body: $body"
        response=$(curl -s -w "\n%{http_code}" -X "$method" "$BASE$path" -H "Content-Type: application/json" -d "$body")
    else
        response=$(curl -s -w "\n%{http_code}" -X "$method" "$BASE$path")
    fi
    status=$(echo "$response" | tail -n1)
    content=$(echo "$response" | sed '$d')
    echo "Status: $status (expected $expected)"
    if [ -n "$content" ]; then
        if command -v jq > /dev/null; then echo "$content" | jq; else echo "$content"; fi
    fi
    if [ "$status" = "$expected" ]; then
        echo "PASS"
        PASS=$((PASS + 1))
    else
        echo "FAIL"
        FAIL=$((FAIL + 1))
    fi
}

if ! curl -s -o /dev/null "$BASE/api/info"; then
    echo "Application is not running on $BASE. Start it with: mvn spring-boot:run"
    exit 1
fi

run "Get all customers" 200 GET "/api/customers"
run "Get customer by id" 200 GET "/api/customers/1"
run "Filter by name" 200 GET "/api/customers?name=john"
run "Create customer" 201 POST "/api/customers" '{"firstName":"Maria","lastName":"Kowalska","email":"maria.kowalska@example.com"}'
run "Update customer" 200 PUT "/api/customers/1" '{"firstName":"John","lastName":"Smith-Updated","email":"john.updated@example.com"}'
run "Delete customer" 204 DELETE "/api/customers/2"
run "Get deleted customer" 404 GET "/api/customers/2"
run "Not found" 404 GET "/api/customers/999"
run "Bad request" 400 POST "/api/customers" '{"firstName":"","lastName":"Test","email":"not-an-email"}'
run "Info" 200 GET "/api/info"
run "Statistics" 200 GET "/api/customers/statistics"

echo "=================================================="
echo "Passed: $PASS  Failed: $FAIL"
[ "$FAIL" -eq 0 ]