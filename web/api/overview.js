function json(res, status, body) {
  res.status(status).setHeader('content-type', 'application/json; charset=utf-8');
  res.end(JSON.stringify(body));
}

module.exports = async function overview(req, res) {
  if (req.method !== 'GET') return json(res, 405, { error: 'method_not_allowed' });
  if (!process.env.ADMIN_TOKEN || req.headers['x-admin-token'] !== process.env.ADMIN_TOKEN) {
    return json(res, 401, { error: 'unauthorized' });
  }
  const base = process.env.SUPABASE_URL;
  const key = process.env.SUPABASE_SERVICE_ROLE_KEY;
  if (!base || !key) return json(res, 503, { error: 'monitoring_not_configured' });

  const response = await fetch(`${base.replace(/\/$/, '')}/rest/v1/app_heartbeats?select=app_version,platform,last_seen&limit=10000`, {
    headers: { apikey: key, authorization: `Bearer ${key}`, Prefer: 'count=exact' },
  });
  if (!response.ok) return json(res, 502, { error: 'storage_failed' });
  const rows = await response.json();
  const cutoff = Date.now() - 30 * 24 * 60 * 60 * 1000;
  const active = rows.filter((row) => Date.parse(row.last_seen) >= cutoff);
  const byVersion = {};
  for (const row of active) byVersion[row.app_version] = (byVersion[row.app_version] || 0) + 1;
  return json(res, 200, { active30d: active.length, totalInstalls: rows.length, byVersion, generatedAt: new Date().toISOString() });
};
