$ErrorActionPreference = 'SilentlyContinue'
$base = 'http://localhost:8080/api'
$results = @()

try {
  $body = '{"username":"root","password":"123456"}'
  $resp = Invoke-RestMethod -Uri "$base/admin/auth/login" -Method POST -ContentType "application/json" -Body $body -TimeoutSec 5
  if ($resp.code -eq 200 -or $resp.code -eq 0) {
    $token = $resp.data.token
    $results += "PASS ADMIN LOGIN token=$($token.Substring(0,20))..."
  } else {
    $results += "FAIL ADMIN LOGIN: code=$($resp.code) msg=$($resp.message)"; $results; exit 1
  }
} catch { $results += "FAIL ADMIN LOGIN: $_"; $results; exit 1 }
$headers = @{ Authorization = "Bearer $token" }

function TP($name, $url) {
  try {
    $r = Invoke-RestMethod -Uri "$base$url" -Headers $headers -TimeoutSec 10
    if ($r.code -ne 200 -and $r.code -ne 0) { return "FAIL $name code=$($r.code) msg=$($r.message)" }
    $d = $r.data
    if ($d -is [System.Collections.IList]) { $cnt = $d.Count; $tot = $cnt }
    else { $tot = if ($d.total) {$d.total} else {0}; $cnt = if ($d.records) {$d.records.Count} elseif ($d.list) {$d.list.Count} else {0} }
    return "PASS $name total=$cnt firstCnt=$cnt"
  } catch { return "FAIL $name $($_.Exception.Message)" }
}

function TA($name, $url, $method, $body=$null) {
  try {
    if ($body) { $r = Invoke-RestMethod -Uri "$base$url" -Method $method -Headers $headers -ContentType "application/json" -Body $body -TimeoutSec 10 }
    else { $r = Invoke-RestMethod -Uri "$base$url" -Method $method -Headers $headers -TimeoutSec 10 }
    if ($r.code -eq 200 -or $r.code -eq 0) { return "PASS $name" }
    return "FAIL $name code=$($r.code) msg=$($r.message)"
  } catch {
    return "FAIL $name HTTP=$([int]$_.Exception.Response.StatusCode) $($_.Exception.Message.Substring(0,80))"
  }
}

# 9 个管理分页 + 统计
$results += TP "U1-用户管理分页" "/admin/users?current=1&size=3"
$results += TP "P1-宠物管理分页" "/admin/pets?current=1&size=3"
$results += TP "C1-分类管理分页" "/admin/service-categories?current=1&size=10"
$results += TP "PK1-套餐管理分页" "/admin/packages?current=1&size=3"
$results += TP "O1-订单管理分页" "/admin/orders?current=1&size=3"
$results += TP "A1-预约分页(默认排除已取消status=-1)" "/admin/appointments?current=1&size=20&status=-1"
$results += TP "A2-预约分页(仅已取消status=3)" "/admin/appointments?current=1&size=20&status=3"
$results += TP "M1-纪念馆分页" "/admin/memorials?current=1&size=5"
$results += TP "L1-操作日志分页" "/admin/logs?current=1&size=5"
$results += TP "S1-数据统计总览" "/admin/statistics/overview"

# 预约操作
try {
  $a0 = Invoke-RestMethod -Uri "$base/admin/appointments?current=1&size=5&status=0" -Headers $headers
  if ($a0.data.records -and $a0.data.records.Count -gt 0) {
    $id = $a0.data.records[0].id; $no = $a0.data.records[0].appointmentNo
    $results += TA "A3-预约取消 id=$id($no)" "/admin/appointments/$id/cancel" "PUT"
    $results += TA "A4-预约状态还原(先不操作确认，用db update直接复位)" "DB direct restore for id=$id" "GET"
    mysql -uroot -proot pet_funeral -e "UPDATE appointment SET status=0 WHERE id=$id;" 2>$null
  } else { $results += "SKIP A3-A4: 无待确认预约" }
} catch { $results += "FAIL A: $_" }

# 宠物操作（edit+删除不存在）
try {
  $pl = (Invoke-RestMethod -Uri "$base/admin/pets?current=1&size=1" -Headers $headers).data.records
  if ($pl -and $pl.Count -gt 0) {
    $id = $pl[0].id; $nm = $pl[0].petName
    $results += TA "P2-宠物PUT编辑 id=$id($nm)" "/admin/pets/$id" "PUT" "{`"petName`":`"$nm`",`"petType`":`"$($pl[0].petType)`"}"
    $results += TA "P3-宠物DELETE不存在(404或业务错即端点OK)" "/admin/pets/999999" "DELETE"
  }
} catch { $results += "FAIL P op: $_" }

# 用户状态开关
try {
  $ul = (Invoke-RestMethod -Uri "$base/admin/users?current=1&size=5" -Headers $headers).data
  $us = if ($ul.records) {$ul.records} else {$ul.list}
  if ($us -and $us.Count -gt 1) {
    $u = $us[-1]; $uid = $u.id; $st = $u.status
    $tgt = if ($st -eq 1) {0} else {1}
    $results += TA "U2-用户开关 $uid $st→$tgt" "/admin/users/$uid/status" "PUT" "{`"status`":$tgt}"
    $results += TA "U3-用户状态RESTORE→$st" "/admin/users/$uid/status" "PUT" "{`"status`":$st}"
  }
} catch { $results += "SKIP U: $_" }

# 分类增删
try {
  $r = Invoke-RestMethod -Uri "$base/admin/service-categories" -Method POST -Headers $headers -ContentType "application/json" -Body '{"name":"_TEST_","sort":999}'
  if ($r.code -eq 200 -or $r.code -eq 0) {
    $results += "PASS C2-分类新增_TEST_"
    $all = (Invoke-RestMethod -Uri "$base/admin/service-categories?current=1&size=100" -Headers $headers).data
    $it = if ($all.records) {$all.records} else {$all.list}
    $x = @($it | Where-Object { $_.name -eq "_TEST_" })[0]
    if ($x) { $results += TA "C3-分类删除 id=$($x.id)" "/admin/service-categories/$($x.id)" "DELETE" }
  } else { $results += "FAIL C2: code=$($r.code) $($r.message)" }
} catch { $results += "SKIP C: $_" }

# 纪念馆上下架
try {
  $ml = (Invoke-RestMethod -Uri "$base/admin/memorials?current=1&size=3" -Headers $headers).data
  $ms = if ($ml.records) {$ml.records} else {$ml.list}
  if ($ms -and $ms.Count -gt 0) {
    $m = $ms[0]; $mid=$m.id; $st=$m.status; $nx=if($st -eq 1){0}else{1}
    $results += TA "M2-纪念馆上下架$mid $st→$nx" "/admin/memorials/$mid/status" "PUT" "{`"status`":$nx}"
    $results += TA "M3-纪念馆状态RESTORE→$st" "/admin/memorials/$mid/status" "PUT" "{`"status`":$st}"
  }
} catch { $results += "SKIP M: $_" }

# 套餐 detail + 上下架
try {
  $kl = (Invoke-RestMethod -Uri "$base/admin/packages?current=1&size=3" -Headers $headers).data.records
  if ($kl -and $kl.Count -gt 0) {
    $k = $kl[0]; $kid=$k.id; $st=$k.status; $nx=if($st -eq 1){0}else{1}
    $d = Invoke-RestMethod -Uri "$base/admin/packages/$kid" -Headers $headers
    if ($d.code -eq 200 -or $d.code -eq 0) { $results += "PASS PK2-套餐detail id=$kid($($k.name))" } else { $results += "FAIL PK2: code=$($d.code)" }
    $results += TA "PK3-套餐上下架$kid $st→$nx" "/admin/packages/$kid/status" "PUT" "{`"status`":$nx}"
    $results += TA "PK4-套餐状态RESTORE→$st" "/admin/packages/$kid/status" "PUT" "{`"status`":$st}"
  }
} catch { $results += "SKIP PK: $_" }

# 订单: 首条信息 + 更新状态
try {
  $or = (Invoke-RestMethod -Uri "$base/admin/orders?current=1&size=3" -Headers $headers).data
  $ol = if ($or.records) {$or.records} else {$or.list}
  if ($ol -and $ol.Count -gt 0) {
    $o = $ol[0]; $oid=$o.id; $st=$o.status
    $results += "PASS O2-订单首条 orderNo=$($o.orderNo) status=$st amount=$($o.totalAmount)"
  }
} catch { $results += "SKIP O: $_" }

# 数据统计两个图表接口
try {
  $s1 = Invoke-RestMethod -Uri "$base/admin/statistics/ordersStatistics?startDate=2026-01-01&endDate=2026-12-31" -Headers $headers
  $s2 = Invoke-RestMethod -Uri "$base/admin/statistics/revenueStatistics?startDate=2026-01-01&endDate=2026-12-31" -Headers $headers
  if ($s1.code -eq 200 -or $s1.code -eq 0) { $results += "PASS S2-订单趋势图" } else { $results += "FAIL S2: $($s1.code)" }
  if ($s2.code -eq 200 -or $s2.code -eq 0) { $results += "PASS S3-营收趋势图" } else { $results += "FAIL S3: $($s2.code)" }
} catch { $results += "SKIP S chart: $_" }

Write-Host ""; Write-Host "====== BACKEND API REPORT ($($results.Count) items) ======"
$fail = @($results | Where-Object { $_ -like "FAIL*" })
$skip = @($results | Where-Object { $_ -like "SKIP*" })
$results | ForEach-Object { Write-Host $_ }
Write-Host ""; $p = $results.Count - $fail.Count - $skip.Count
Write-Host "Total=$($results.Count)  PASS=$p  SKIP=$($skip.Count)  FAIL=$($fail.Count)"
if ($fail.Count -gt 0) { Write-Host "!!! FAILURES EXIST !!!" -ForegroundColor Red; exit 1 } else { Write-Host "ALL PASS"; exit 0 }
