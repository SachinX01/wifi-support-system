#!/bin/bash
# End-to-end API test. Prints: ID | description | expected | actual | PASS/FAIL
B=http://localhost:8080
D=$(mktemp -d)
RUN=$(date +%s)
PASS=0; FAIL=0

# req <id> <desc> <expected> <cookiejar> <method> <url> [json]
req() {
  local id=$1 desc=$2 exp=$3 jar=$4 m=$5 url=$6 body=$7
  local args=(-s -o "$D/body" -w "%{http_code}" -X "$m" -b "$D/$jar" -c "$D/$jar" "$B$url")
  [ -n "$body" ] && args+=(-H "Content-Type: application/json" -d "$body")
  local code; code=$(curl "${args[@]}")
  if [ "$code" = "$exp" ]; then r=PASS; PASS=$((PASS+1)); else r=FAIL; FAIL=$((FAIL+1)); fi
  echo "$id | $desc | $exp | $code | $r | $(head -c 160 "$D/body")"
}
json() { python -c "import json,sys;print(json.load(open(sys.argv[1]))$1)" "$D/body" 2>/dev/null; }

EMAIL="cust$RUN@test.com"; EMAIL2="other$RUN@test.com"
req T01 "Customer register" 200 c POST /api/auth/register "{\"name\":\"Test Customer\",\"email\":\"$EMAIL\",\"phone\":\"9876543210\",\"password\":\"cust123\"}"
req T02 "Register same email again" 400 c POST /api/auth/register "{\"name\":\"X\",\"email\":\"$EMAIL\",\"password\":\"cust123\"}"
req T03 "Register invalid email" 400 c POST /api/auth/register "{\"name\":\"X\",\"email\":\"bad\",\"password\":\"cust123\"}"
req T04 "Customer login wrong password" 401 c POST /api/auth/login "{\"role\":\"CUSTOMER\",\"loginId\":\"$EMAIL\",\"password\":\"wrong\"}"
req T05 "API without login" 401 none GET /api/customer/tickets
req T06 "Customer login" 200 c POST /api/auth/login "{\"role\":\"CUSTOMER\",\"loginId\":\"$EMAIL\",\"password\":\"cust123\"}"
grep -q password "$D/body" && echo "T06b | password leaked in login response | FAIL" || echo "T06b | no password in login response | PASS"
req T07 "Active categories (public)" 200 c GET /api/categories
req T08 "Submit complaint cat 2" 201 c POST /api/customer/tickets '{"categoryId":2,"description":"Speed is 1 Mbps instead of 100","priority":"HIGH"}'
T1=$(json "['ticketId']")
req T09 "Duplicate active complaint cat 2" 409 c POST /api/customer/tickets '{"categoryId":2,"description":"again","priority":"LOW"}'
req T10 "Complaint missing description" 400 c POST /api/customer/tickets '{"categoryId":1,"priority":"LOW"}'
req T11 "Complaint invalid priority" 400 c POST /api/customer/tickets '{"categoryId":1,"description":"x","priority":"URGENT"}'
req T12 "Submit complaint cat 1 (to cancel)" 201 c POST /api/customer/tickets '{"categoryId":1,"description":"No internet","priority":"MEDIUM"}'
T2=$(json "['ticketId']")
req T13 "Customer lists own complaints" 200 c GET /api/customer/tickets
req T14 "Customer calls agent API" 403 c GET /api/agent/tickets
req T15 "Customer calls admin API" 403 c GET /api/admin/dashboard
req T16 "Customer cancels OPEN complaint" 200 c PUT /api/customer/tickets/$T2/cancel
req T17 "Cancel already-cancelled complaint" 409 c PUT /api/customer/tickets/$T2/cancel
req T18 "New complaint cat 1 after cancel allowed" 201 c POST /api/customer/tickets '{"categoryId":1,"description":"No internet again","priority":"LOW"}'
T3=$(json "['ticketId']")

# second customer cannot see first customer's ticket
req T19 "Register 2nd customer" 200 c2 POST /api/auth/register "{\"name\":\"Other\",\"email\":\"$EMAIL2\",\"password\":\"pass123\"}"
req T20 "2nd customer login" 200 c2 POST /api/auth/login "{\"role\":\"CUSTOMER\",\"loginId\":\"$EMAIL2\",\"password\":\"pass123\"}"
req T21 "2nd customer views other's ticket" 403 c2 GET /api/tickets/$T1
req T22 "2nd customer cancels other's ticket" 403 c2 PUT /api/customer/tickets/$T1/cancel

# agent
req T23 "Agent login" 200 a POST /api/auth/login '{"role":"AGENT","loginId":"agent@wifi.com","password":"agent123"}'
AGID=$(json "['id']")
req T24 "Agent unassigned list" 200 a GET /api/agent/tickets/unassigned
req T25 "Agent assigns technician before pick" 403 a PUT /api/agent/tickets/$T1/technician '{"technicianId":1}'
req T26 "Agent picks complaint" 200 a PUT /api/agent/tickets/$T1/pick
req T27 "Agent picks same complaint again" 409 a PUT /api/agent/tickets/$T1/pick
req T28 "Agent invalid status RESOLVED via status API" 400 a PUT /api/agent/tickets/$T1/status '{"status":"RESOLVED"}'
req T29 "Agent sets IN_PROGRESS" 200 a PUT /api/agent/tickets/$T1/status '{"status":"IN_PROGRESS"}'
req T30 "Agent close before resolve (invalid)" 409 a PUT /api/agent/tickets/$T1/status '{"status":"CLOSED"}'
req T31 "Agent internal remark" 200 a POST /api/agent/tickets/$T1/remarks '{"remarks":"INTERNAL-SECRET line noise high"}'
req T32 "Agent assigns technician" 200 a PUT /api/agent/tickets/$T1/technician '{"technicianId":1}'
req T33 "Agent calls admin API" 403 a GET /api/admin/agents

# customer must not see internal remark
req T34 "Customer views history" 200 c GET /api/tickets/$T1/history
grep -q INTERNAL-SECRET "$D/body" && echo "T34b | internal remark hidden from customer | FAIL" || echo "T34b | internal remark hidden from customer | PASS"
req T35 "Customer cancel nonexistent ticket" 404 c PUT /api/customer/tickets/999999/cancel
req T36 "Invalid ticket id text" 400 c GET /api/tickets/abc

# technician
req T37 "Technician login" 200 t POST /api/auth/login '{"role":"TECHNICIAN","loginId":"tech@wifi.com","password":"tech123"}'
req T38 "Technician job list" 200 t GET /api/technician/jobs
req T39 "Technician work update" 200 t POST /api/technician/jobs/$T1/remarks '{"remarks":"TECHWORK replaced cable"}'
req T40 "Technician calls admin API" 403 t GET /api/admin/customers
req T41 "Technician resolves w/o remarks" 400 t PUT /api/technician/jobs/$T1/resolve '{"customerVisible":true}'
req T42 "Technician resolves (visible)" 200 t PUT /api/technician/jobs/$T1/resolve '{"remarks":"Damaged cable replaced, speed now 100 Mbps","customerVisible":true}'
req T43 "Technician views unrelated ticket" 403 t GET /api/tickets/$T3

# customer sees resolution + technician name
req T44 "Customer views ticket details" 200 c GET /api/tickets/$T1
echo "T44b | details: technician=$(json "['technicianName']") status=$(json "['status']") resolution=$(json "['resolutionRemarks']")"
req T45 "Customer cancel RESOLVED ticket" 409 c PUT /api/customer/tickets/$T1/cancel
req T46 "Agent closes resolved complaint" 200 a PUT /api/agent/tickets/$T1/status '{"status":"CLOSED"}'
req T47 "Agent reopen CLOSED (not allowed)" 400 a PUT /api/agent/tickets/$T1/status '{"status":"OPEN"}'

# admin
req T48 "Admin login wrong password" 401 ad POST /api/auth/login '{"role":"ADMIN","loginId":"admin","password":"x"}'
req T49 "Admin login" 200 ad POST /api/auth/login '{"role":"ADMIN","loginId":"admin","password":"admin123"}'
req T50 "Admin dashboard" 200 ad GET /api/admin/dashboard
req T51 "Admin reports" 200 ad GET /api/admin/reports
req T52 "Admin all tickets" 200 ad GET /api/admin/tickets
req T53 "Admin tickets filter OPEN" 200 ad GET "/api/admin/tickets?status=OPEN"
req T54 "Admin assigns agent to ticket T3" 200 ad PUT /api/admin/tickets/$T3/agent "{\"agentId\":$AGID}"
req T55 "Admin assigns technician to T3" 200 ad PUT /api/admin/tickets/$T3/technician '{"technicianId":1}'
req T56 "Admin resolves T3 (not visible)" 200 ad PUT /api/admin/tickets/$T3/resolve '{"remarks":"HIDDEN-RES router reset","customerVisible":false}'
req T57 "Customer views T3" 200 c GET /api/tickets/$T3
grep -q HIDDEN-RES "$D/body" && echo "T57b | non-visible resolution hidden | FAIL" || echo "T57b | non-visible resolution hidden | PASS"
req T58 "Admin add agent" 200 ad POST /api/admin/agents "{\"name\":\"Agent $RUN\",\"email\":\"ag$RUN@wifi.com\",\"phone\":\"9111111111\",\"password\":\"pass123\"}"
req T59 "Admin list agents" 200 ad GET /api/admin/agents
NEWAG=$(python -c "import json,sys;print([a['agentId'] for a in json.load(open(sys.argv[1])) if a['email']=='ag$RUN@wifi.com'][0])" "$D/body")
grep -q password "$D/body" && echo "T59b | passwords leaked in agent list | FAIL" || echo "T59b | no passwords in agent list | PASS"
req T60 "Admin update agent" 200 ad PUT /api/admin/agents/$NEWAG "{\"name\":\"Agent Renamed\",\"email\":\"ag$RUN@wifi.com\",\"phone\":\"9111111112\"}"
req T61 "Admin delete agent" 200 ad DELETE /api/admin/agents/$NEWAG
req T62 "Admin delete agent with tickets" 409 ad DELETE /api/admin/agents/$AGID
req T63 "Admin add category" 200 ad POST /api/admin/categories "{\"categoryName\":\"Test Cat $RUN\",\"description\":\"t\",\"active\":true}"
req T64 "Admin add duplicate category" 409 ad POST /api/admin/categories "{\"categoryName\":\"Test Cat $RUN\"}"
req T65 "Admin list customers" 200 ad GET /api/admin/customers
req T66 "Admin delete missing technician" 404 ad DELETE /api/admin/technicians/999999
req T67 "Notifications customer" 200 c GET /api/notifications
req T68 "Notifications agent" 200 a GET /api/notifications
req T69 "Logout customer" 200 c POST /api/auth/logout
req T70 "API after logout" 401 c GET /api/customer/tickets
req T71 "Static login page" 200 none GET /index.html

echo "TOTAL PASS=$PASS FAIL=$FAIL"
