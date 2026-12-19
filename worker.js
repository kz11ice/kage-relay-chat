export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const headers = { "content-type": "application/json; charset=utf-8" };

    if (request.method === "POST" && url.pathname === "/send") {
      const payload = await request.json().catch(() => null);
      const to = (payload?.to || "").trim();
      const body = (payload?.body || "").trim();
      if (!to || !body) {
        return new Response(JSON.stringify({ ok: false, error: "invalid_payload" }), { status: 400, headers });
      }

      const id = `${Date.now()}-${crypto.randomUUID().slice(0, 8)}`;
      const key = `box:${to}:${id}`;
      await env.RELAY_KV.put(key, JSON.stringify({ id, body, ts: Date.now() }), {
        expirationTtl: 86400,
      });
      return new Response(JSON.stringify({ ok: true, id }), { status: 200, headers });
    }

    if (request.method === "GET" && url.pathname === "/poll") {
      const box = (url.searchParams.get("box") || "").trim();
      if (!box) {
        return new Response(JSON.stringify({ ok: false, error: "missing_box" }), { status: 400, headers });
      }

      const prefix = `box:${box}:`;
      const list = await env.RELAY_KV.list({ prefix });
      const messages = [];

      for (const item of list.keys) {
        const raw = await env.RELAY_KV.get(item.name);
        if (raw) {
          messages.push(JSON.parse(raw));
        }
        await env.RELAY_KV.delete(item.name);
      }

      return new Response(JSON.stringify({ ok: true, messages }), { status: 200, headers });
    }

    return new Response(JSON.stringify({ ok: false, error: "not_found" }), { status: 404, headers });
  },
};
