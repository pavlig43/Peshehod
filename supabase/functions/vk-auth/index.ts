// Follow this setup guide to integrate the Deno language server with your editor:
// https://deno.land/manual/getting_started/setup_your_environment
// This enables autocomplete, go to definition, etc.

// Setup type definitions for built-in Supabase Runtime APIs
import "@supabase/functions-js/edge-runtime.d.ts";
import { type SupabaseContext, withSupabase } from "@supabase/server";

async function getVkUserId(accessToken: string): Promise<string> {
  const clientId = Deno.env.get("VK_CLIENT_ID");
  if (!clientId) {
    throw new Error("Missing VK_CLIENT_ID");
  }

  const response = await fetch(
    `https://id.vk.ru/oauth2/user_info?client_id=${encodeURIComponent(clientId)}`,
    {
      method: "POST",
      body: new URLSearchParams({ access_token: accessToken }),
      signal: AbortSignal.timeout(10000),
    }
  );

  if (!response.ok) {
    throw new Error(`VK user_info failed: ${response.status}`);
  }

  const data = await response.json();
  const userId = data?.user?.user_id;
  const validId = typeof userId === "string"
    ? /^[1-9]\d*$/.test(userId)
    : Number.isSafeInteger(userId) && userId > 0;
  if (data?.error || !validId) {
    throw new Error("Invalid VK user_info response");
  }

  return String(userId);
}

async function resolveUser(
  supabaseAdmin: SupabaseContext["supabaseAdmin"],
  vkUserId: string
): Promise<string> {
  async function findUserId(): Promise<string | null> {
    const { data, error } = await supabaseAdmin
      .from("vk_identities")
      .select("user_id")
      .eq("vk_user_id", vkUserId)
      .maybeSingle();

    if (error) throw error;
    return data?.user_id ?? null;
  }

  const existingUserId = await findUserId();
  if (existingUserId) return existingUserId;

  const { data, error } = await supabaseAdmin.auth.admin.createUser({
    email: `${crypto.randomUUID()}@vk.peshehod.test`,
    email_confirm: true,
  });
  if (error) throw error;

  const userId = data.user.id;
  const { error: linkError } = await supabaseAdmin
    .from("vk_identities")
    .insert({ vk_user_id: vkUserId, user_id: userId });

  if (!linkError) return userId;

  // При одновременном входе другой запрос мог сохранить привязку первым.
  const linkedUserId = await findUserId();
  if (linkedUserId === userId) return userId;

  const { error: deleteError } = await supabaseAdmin.auth.admin.deleteUser(userId);
  if (deleteError) throw deleteError;
  if (linkedUserId) return linkedUserId;
  throw linkError;
}

async function getHashedToken(
  supabaseAdmin: SupabaseContext["supabaseAdmin"],
  userId: string
): Promise<string> {
  const { data, error } = await supabaseAdmin.auth.admin.getUserById(userId);
  if (error) throw error;
  if (data.user.id !== userId || !data.user.email) {
    throw new Error("Invalid Supabase user");
  }

  const { data: link, error: linkError } = await supabaseAdmin.auth.admin.generateLink({
    type: "magiclink",
    email: data.user.email,
  });
  if (linkError) throw linkError;

  // Адрес мог перейти к другому аккаунту между двумя запросами.
  if (link.user.id !== userId || !link.properties.hashed_token) {
    throw new Error("Invalid Supabase sign-in link");
  }

  return link.properties.hashed_token;
}

export default {
  fetch: withSupabase({ auth: "publishable" }, async (req, ctx) => {
    const { accessToken, deviceId } = await req.json();

    if (!accessToken || !deviceId) {
      return Response.json(
        { error: "Missing accessToken or deviceId" },
        { status: 400 }
      );
    }

    let vkUserId: string;
    try {
      vkUserId = await getVkUserId(accessToken);
    } catch {
      return Response.json(
        { error: "VK verification failed" },
        { status: 502 }
      );
    }

    try {
      const userId = await resolveUser(ctx.supabaseAdmin, vkUserId);
      const hashedToken = await getHashedToken(ctx.supabaseAdmin, userId);
      return Response.json(
        { hashed_token: hashedToken },
        { headers: { "Cache-Control": "no-store" } }
      );
    } catch {
      return Response.json(
        { error: "Supabase sign-in failed" },
        { status: 500 }
      );
    }
  }),
};
