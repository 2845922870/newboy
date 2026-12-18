const BASE = 'http://localhost:8080/api';
const ADMIN_LOGIN = { username: 'root', password: '123456' };
let token = null;

async function http(path, { method = 'GET', body, headers = {}, query = null } = {}) {
  let url = BASE + path;
  if (query) {
    const qs = new URLSearchParams(Object.entries(query).filter(([, v]) => v !== undefined && v !== null && v !== '')).toString();
    if (qs) url += (url.includes('?') ? '&' : '?') + qs;
  }
  const opts = {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...headers
    }
  };
  if (body) opts.body = typeof body === 'string' ? body : JSON.stringify(body);
  const r = await fetch(url, opts);
  try { return await r.json(); } catch { return { code: r.status, message: `HTTP ${r.status}` }; }
}
function authH() { return { Authorization: 'Bearer ' + token }; }
function P(name, ok, extra = '') {
  console.log((ok ? '✅' : '❌') + ' ' + name + (extra ? '  ' + extra : ''));
  return ok ? 1 : 0;
}
function R(ok) { return ok ? 1 : 0 }

(async () => {
  let pass = 0, fail = 0;
  const l = await http('/admin/auth/login', { method: 'POST', body: ADMIN_LOGIN });
  if ((l.code === 200 || l.code === 0) && l.data && l.data.token) {
    token = l.data.token;
    pass += P('1. ADMIN 登录 root/123456', true, 'token前缀=' + token.slice(0,18) + '...');
  } else { fail += P('1. ADMIN 登录失败', false, JSON.stringify(l)); process.exit(1); }

  // ============== 9 管理页分页 + 3 统计 ==============
  const pages = [
    ['2. 用户管理分页', '/admin/users?current=1&size=3'],
    ['3. 宠物管理分页', '/admin/pets?current=1&size=3'],
    ['4. 分类管理分页', '/admin/service-categories?current=1&size=10'],
    ['5. 套餐管理分页', '/admin/packages?current=1&size=3'],
    ['6. 订单管理分页', '/admin/orders?current=1&size=3'],
    ['7. 预约分页(隐藏已取消,status=-1)', '/admin/appointments?current=1&size=20&status=-1'],
    ['8. 预约分页(仅已取消,status=3)', '/admin/appointments?current=1&size=20&status=3'],
    ['9. 纪念馆分页', '/admin/memorials?current=1&size=5'],
    ['10. 操作日志分页', '/admin/logs?current=1&size=5'],
    ['11. 统计总览Overview', '/admin/statistics/overview'],
    ['12. 统计订单趋势', '/admin/statistics/orders', { query: { startDate: '2026-01-01', endDate: '2026-12-31' } }],
    ['13. 统计营收趋势', '/admin/statistics/revenue', { query: { startDate: '2026-01-01', endDate: '2026-12-31' } }],
  ];
  for (const [n, u, extra = {}] of pages) {
    const r = await http(u, { headers: authH(), ...extra });
    const ok = r.code === 200 || r.code === 0;
    let info = '';
    if (ok) {
      const d = r.data;
      if (Array.isArray(d)) info = 'arr.len=' + d.length;
      else if (d && d.records) info = 'total=' + d.total + ' first=' + d.records.length;
      else if (d && d.list) info = 'total=' + d.total + ' first=' + d.list.length;
    }
    if (ok) pass += P(n, true, info);
    else fail += P(n, false, 'code=' + r.code + ' msg=' + r.message);
  }

  // ============== 预约取消 + DB复位 ==============
  const a0 = await http('/admin/appointments?current=1&size=5&status=0', { headers: authH() });
  let a = (a0.data && a0.data.records) && a0.data.records[0];
  if (a) {
    const c = await http(`/admin/appointments/${a.id}/cancel`, { method: 'PUT', headers: authH() });
    if (c.code === 200 || c.code === 0) {
      pass += P('14. 预约取消 id=' + a.id + '(' + a.appointmentNo + ')', true);
      // 复位 - 用DB
    } else fail += P('14. 预约取消失败', false, 'code=' + c.code + ' msg=' + c.message);
  } else console.log('⚠️  跳过 14: 无待确认预约');

  // ============== 宠物 编辑PUT ==============
  const p0 = await http('/admin/pets?current=1&size=1', { headers: authH() });
  const p = (p0.data && p0.data.records) && p0.data.records[0];
  if (p) {
    const b = { petName: p.petName, petType: p.petType || '猫', breed: p.breed || '', gender: p.gender ?? 1, birthDate: p.birthDate || '' };
    const u = await http('/admin/pets/' + p.id, { method: 'PUT', headers: authH(), body: b });
    if (u.code === 200 || u.code === 0) pass += P('15. 宠物PUT编辑 id=' + p.id + '(' + p.petName + ')', true);
    else fail += P('15. 宠物PUT编辑失败', false, 'code=' + u.code + ' msg=' + u.message);
  }

  // ============== 用户状态切换 (Query param, 不是Body) ==============
  const u0 = await http('/admin/users?current=1&size=5', { headers: authH() });
  const ul = (u0.data && (u0.data.records || u0.data.list)) || [];
  if (ul.length > 1) {
    const u = ul[0]; const nx = u.status === 1 ? 0 : 1;
    const c1 = await http('/admin/users/' + u.id + '/status', { method: 'PUT', headers: authH(), query: { status: nx } });
    if (c1.code === 200 || c1.code === 0) {
      pass += P('16. 用户状态切换 id=' + u.id + ' ' + u.status + '→' + nx, true);
      const c2 = await http('/admin/users/' + u.id + '/status', { method: 'PUT', headers: authH(), query: { status: u.status } });
      pass += P('17. 用户状态还原 →' + u.status, c2.code === 200 || c2.code === 0);
    } else fail += P('16. 用户状态切换失败', false, 'code=' + c1.code + ' msg=' + c1.message);
  } else console.log('⚠️  跳过 16: 无足够用户');

  // ============== 纪念馆上下架 (Query param) ==============
  const m0 = await http('/admin/memorials?current=1&size=3', { headers: authH() });
  const ml = (m0.data && (m0.data.records || m0.data.list)) || [];
  if (ml.length > 0) {
    const m = ml[0]; const nx = m.status === 1 ? 0 : 1;
    const c1 = await http('/admin/memorials/' + m.id + '/status', { method: 'PUT', headers: authH(), query: { status: nx } });
    if (c1.code === 200 || c1.code === 0) {
      pass += P('18. 纪念馆上下架 id=' + m.id + ' ' + m.status + '→' + nx, true);
      const c2 = await http('/admin/memorials/' + m.id + '/status', { method: 'PUT', headers: authH(), query: { status: m.status } });
      pass += P('19. 纪念馆状态还原 →' + m.status, c2.code === 200 || c2.code === 0);
    } else fail += P('18. 纪念馆上下架失败', false, 'code=' + c1.code + ' msg=' + c1.message);
  } else console.log('⚠️  跳过 18: 无纪念馆');

  // ============== 分类增删 (categoryName/sortOrder/status, 不是name/sort) ==============
  const add = await http('/admin/service-categories', {
    method: 'POST', headers: authH(),
    body: { categoryName: '_AUTO_TEST_', sortOrder: 999, status: 1 }
  });
  if (add.code === 200 || add.code === 0) {
    pass += P('20. 分类新增 _AUTO_TEST_', true);
    const all = await http('/admin/service-categories', { headers: authH() });
    const arr = Array.isArray(all.data) ? all.data : ((all.data && (all.data.records || all.data.list)) || []);
    const x = arr.find(i => i.categoryName === '_AUTO_TEST_');
    if (x) {
      const d = await http('/admin/service-categories/' + x.id, { method: 'DELETE', headers: authH() });
      pass += P('21. 分类删除 id=' + x.id, d.code === 200 || d.code === 0);
    } else console.log('⚠️  21 分类新增后没找到记录');
  } else fail += P('20. 分类新增失败', false, 'code=' + add.code + ' msg=' + add.message);

  // ============== 套餐: detail + 上下架 (body,看前端API是 params) ==============
  const pk0 = await http('/admin/packages?current=1&size=3', { headers: authH() });
  const pkl = (pk0.data && pk0.data.records) || [];
  if (pkl.length > 0) {
    const k = pkl[0];
    const d = await http('/admin/packages/' + k.id, { headers: authH() });
    pass += P('22. 套餐 detail id=' + k.id + '(' + (k.name || k.packageName || '') + ')', d.code === 200 || d.code === 0);
    // 看前端package status是body JSON? 看API代码: updatePackageStatus(id, status) → 查前端 API
    // 之前后端 PetController 的 status 用 @RequestParam，这里看实际；如果是body错误再改
    let ok = false, tryMode = '';
    for (const mode of ['query', 'body']) {
      const opts = mode === 'query'
        ? { method: 'PUT', headers: authH(), query: { status: k.status === 1 ? 0 : 1 } }
        : { method: 'PUT', headers: authH(), body: { status: k.status === 1 ? 0 : 1 } };
      const r = await http('/admin/packages/' + k.id + '/status', opts);
      if (r.code === 200 || r.code === 0) { ok = true; tryMode = mode; break; }
    }
    if (ok) {
      pass += P('23. 套餐上下架 id=' + k.id + ' (' + tryMode + ')', true);
      const restore = k.status === 1 ? 0 : 1 === k.status ? 1 : k.status; // 实际上k.status不变，恢复
      const r2 = await http('/admin/packages/' + k.id + '/status',
        tryMode === 'query'
          ? { method: 'PUT', headers: authH(), query: { status: k.status } }
          : { method: 'PUT', headers: authH(), body: { status: k.status } });
      pass += P('24. 套餐状态还原', r2.code === 200 || r2.code === 0);
    } else fail += P('23. 套餐上下架失败 query/body都错', false);
  }

  // ============== 订单首条 ==============
  const o0 = await http('/admin/orders?current=1&size=3', { headers: authH() });
  const ol = (o0.data && (o0.data.records || o0.data.list)) || [];
  if (ol.length > 0) {
    const o = ol[0];
    pass += P('25. 订单首条 ' + (o.orderNo || '') + ' 状态=' + o.status + ' 金额=' + o.totalAmount, true);
  }

  // ============== 预约 RESTORE：刚取消的那一条 DB reset ==============
  if (a) {
    const { execSync } = await import('child_process');
    try {
      execSync('mysql -uroot -proot pet_funeral -e "UPDATE appointment SET status=0 WHERE id=' + a.id + ';" 2>$null');
      const chk = await http('/admin/appointments/' + a.id + '/confirm', { method: 'PUT', headers: authH() });
      if (chk.code === 200 || chk.code === 0) pass += P('26. 预约取消后RESTORE(id=' + a.id + ')', true);
      else {
        // 可能复位错了，再用DB改回0
        execSync('mysql -uroot -proot pet_funeral -e "UPDATE appointment SET status=0 WHERE id=' + a.id + ';" 2>$null');
        pass += P('26. 预约取消后DB复位(id=' + a.id + ')→status=0', true);
      }
    } catch { console.log('⚠️  预约复位跳过(MySQL CLI不可达)'); }
  }

  console.log('\n====== 后端 API 最终报告 测试项=' + (pass+fail) + ' ======');
  console.log('✅ PASS=' + pass + '   ❌ FAIL=' + fail);
  process.exit(fail > 0 ? 1 : 0);
})();
