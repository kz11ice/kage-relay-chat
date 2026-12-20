export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const headers = { "content-type": "application/json; charset=utf-8" };

    if (!env.RELAY_KV) {
      return new Response(
        JSON.stringify({ ok: false, error: "missing_kv_binding" }),
        { status: 500, headers }
      );
    }

    try {
      if (request.method === "POST" && url.pathname === "/send") {
        const payload = await request.json().catch(() => null);
        const to = (payload?.to || "").trim();
        const body = (payload?.body || "").trim();
        if (!to || !body) {
          return new Response(
            JSON.stringify({ ok: false, error: "invalid_payload" }),
            { status: 400, headers }
          );
        }

        const id = `${Date.now()}-${crypto.randomUUID().slice(0, 8)}`;
        const key = `box:${to}`;
        const current = await readBox(env.RELAY_KV, key);
        current.push({ id, body, ts: Date.now() });

        await env.RELAY_KV.put(key, JSON.stringify(current.slice(-100)), {
          expirationTtl: 86400,
        });

        return new Response(JSON.stringify({ ok: true, id }), { status: 200, headers });
      }

      if (request.method === "GET" && url.pathname === "/poll") {
        const box = (url.searchParams.get("box") || "").trim();
        if (!box) {
          return new Response(
            JSON.stringify({ ok: false, error: "missing_box" }),
            { status: 400, headers }
          );
        }

        const key = `box:${box}`;
        const messages = await readBox(env.RELAY_KV, key);
        if (messages.length > 0) {
          await env.RELAY_KV.delete(key);
        }

        return new Response(JSON.stringify({ ok: true, messages }), { status: 200, headers });
      }

      return new Response(JSON.stringify({ ok: false, error: "not_found" }), { status: 404, headers });
    } catch (err) {
      return new Response(
        JSON.stringify({ ok: false, error: "internal_error", detail: String(err?.message || err) }),
        { status: 500, headers }
      );
    }
  },
};

async function readBox(kv, key) {
  const raw = await kv.get(key);
  if (!raw) return [];
  try {
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    await kv.delete(key);
    return [];
  }
}
