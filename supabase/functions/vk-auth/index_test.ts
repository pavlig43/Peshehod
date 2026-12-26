import postgres from "npm:postgres@3.4.7";
import handler from "./index.ts";

const api = "http://127.0.0.1:54321";
const db = Deno.env.get("DB_URL")!;
const key = Deno.env.get("SUPABASE_PUBLISHABLE_KEY")!;
const http = globalThis.fetch;

function check(ok: unknown, message: string): asserts ok {
  if (!ok) throw new Error(message);
}

check(Deno.env.get("SUPABASE_URL") === api && new URL(db).host === "127.0.0.1:54322", "Local only");

async function scenario(n: number) {
  const sql = postgres(db, { max: 1, prepare: false });
  const a = "9" + BigInt("0x" + crypto.randomUUID().replaceAll("-", "").slice(0, 14));
  const b = a + "1";
  let fault = n;
  const created: string[] = [];

  async function counts(users: number, links: number, sessions: number) {
    const [row] = await sql`select
      (select count(*)::int from auth.users where id = any(${sql.array(created)}::uuid[])) users,
      (select count(*)::int from public.vk_identities where vk_user_id in (${a},${b})) links,
      (select count(*)::int from auth.sessions where user_id = any(${sql.array(created)}::uuid[]) ) sessions`;
    check(row.users === users && row.links === links && row.sessions === sessions,
      "Unexpected users / links / sessions: " + [row.users, row.links, row.sessions].join("/"));
  }

  async function owner(vk: string) {
    const rows = await sql`select user_id from public.vk_identities where vk_user_id = ${vk}`;
    check(rows.length === 1 && created.includes(rows[0].user_id), "Missing test identity");
    return rows[0].user_id;
  }

  let current = a;
  globalThis.fetch = async (input, init) => {
    const url = new URL(input instanceof Request ? input.url : input.toString());
    const method = init?.method ?? (input instanceof Request ? input.method : "GET");
    if (url.origin === "https://id.vk.ru" && url.pathname === "/oauth2/user_info") {
      if (fault === 6) return Response.json({ error: "invalid_token" }, { status: 401 });
      if (fault === 7) {
        const signal = init?.signal;
        check(signal, "Missing VK timeout");
        return await new Promise<Response>((_, reject) =>
          signal.addEventListener("abort", () => reject(signal.reason), { once: true })
        );
      }
      return Response.json({ user: { user_id: current } });
    }
    check(url.origin === api, "Unexpected upstream");
    if (method === "POST" &&
        ((fault === 5 && url.pathname === "/rest/v1/vk_identities") ||
         (fault === 8 && url.pathname === "/auth/v1/admin/generate_link"))) {
      return Response.json({ message: "test fault" }, { status: 400 });
    }
    const res = await http(input, init);
    if (method === "POST" && url.pathname === "/auth/v1/admin/users" && res.ok) {
      const user = await res.clone().json();
      check(user.email.endsWith("@vk.peshehod.test"), "Unexpected account");
      created.push(user.id);
    }
    return res;
  };

  async function invoke(status = 200) {
    const result = await handler.fetch(new Request(api + "/functions/v1/vk-auth", {
      method: "POST",
      headers: { apikey: key, "Content-Type": "application/json" },
      body: JSON.stringify({ accessToken: "fixture", deviceId: "same-device" }),
    }));
    check(result.status === status, "vk-auth HTTP " + result.status + ", expected " + status);
    return result;
  }

  async function login() {
    const { hashed_token } = await (await invoke()).json();
    check(hashed_token, "Missing sign-in link");
    const response = await http(api + "/auth/v1/verify", {
      method: "POST",
      headers: { apikey: key, "Content-Type": "application/json" },
      body: JSON.stringify({ type: "magiclink", token_hash: hashed_token }),
    });
    check(response.ok, "Verification failed");
    const session = await response.json();
    check(session.user.id === await owner(current), "Wrong session owner");
    return session;
  }

  try {
    await counts(0, 0, 0);
    let previous;
    if (n >= 4) {
      const started = performance.now();
      // № 4 discards the completed response before OTP verification.
      await invoke(n === 4 ? 200 : n === 6 || n === 7 ? 502 : 500);
      if (n === 7) check(performance.now() - started >= 9900, "VK timeout did not fire");
      if (n === 5) check(created.length === 1, "User creation was not reached");
      if (n === 4 || n === 8) {
        await counts(1, 1, 0);
        previous = await owner(a);
      } else {
        await counts(0, 0, 0);
      }
      if (n === 6) return;
      fault = 0;
    }
    const first = await login();
    await counts(1, 1, 1);
    if (previous) check(previous === first.user.id, "Retry replaced user");
    if (n === 2 || n === 3) {
      const logout = await http(api + "/auth/v1/logout?scope=local", {
        method: "POST", headers: { apikey: key, Authorization: "Bearer " + first.access_token },
      });
      check(logout.ok, "Logout failed");
      await logout.body?.cancel();
      await counts(1, 1, 0);
      if (n === 3) current = b;
      const second = await login();
      check((first.user.id === second.user.id) === (n === 2), "Account mismatch");
      check(await owner(a) === first.user.id, "First identity changed");
      await counts(n - 1, n - 1, 1);
    }
  } finally {
    globalThis.fetch = http;
    try {
      for (const id of created) {
        await sql`delete from auth.users where id = ${id} and email like '%@vk.peshehod.test'`;
      }
      await counts(0, 0, 0);
    } finally {
      await sql.end();
    }
  }
}

for (let n = 1; n <= 8; n++) {
  Deno.test("vk" + n, () => scenario(n));
}
