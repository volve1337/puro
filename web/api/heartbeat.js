const MAX_ID = 128;
const MAX_VERSION = 32;

function json(res, status, body) {
  res.status(status).setHeader('content-type', 'application/json; charset=utf-8');
  res.end(JSON.stringify(body));
}

function validText(value, max) {
  return typeof value === 'string' && value.length > 0 && value.length <= max && /^[A-Za-z0-9._~-]+$/.test(value);
}

module.exports = async function heartbeat(req, res) {
  if (req.method !== 'POST') return json(res, 405, { error: 'method_not_allowed' });
  const base = process.env.SUPABASE_URL;
  const key = process.env.SUPABASE_SERVICE_ROLE_KEY;
  if (!base || !key) return json(res, 503, { error: 'monitoring_not_configured' });

  let payload;
  try {
    payload = typeof req.body === 'object' ? req.body : JSON.parse(req.body || '{}');
  } catch (_) {
    return json(res, 400, { error: 'invalid_json' });
  }
  const installId = payload.installId;
  const version = payload.version;
  const platform = payload.platform || 'android';
  if (!validText(installId, MAX_ID) || !validText(version, MAX_VERSION) || !validText(platform, 24)) {
    return json(res, 400, { error: 'invalid_payload' });
  }

  const response = await fetch(`${base.replace(/\/$/, '')}/rest/v1/app_heartbeats?on_conflict=install_id`, {
    method: 'POST',
    headers: {
      apikey: key,
      authorization: `Bearer ${key}`,
      'content-type': 'application/json',
      Prefer: 'resolution=merge-duplicates,return=minimal',
    },
    body: JSON.stringify({ install_id: installId, app_version: version, platform, last_seen: new Date().toISOString() }),
  });
  if (!response.ok) return json(res, 502, { error: 'storage_failed' });
  return json(res, 200, { ok: true });
};
