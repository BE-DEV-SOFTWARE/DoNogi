import { getSession, Session, setSession } from "@/auth/session";
import axios, { AxiosError, InternalAxiosRequestConfig } from "axios";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { api } from "./axios";

const session = (accessToken: string): Session => ({
  accessToken,
  refreshToken: "refresh",
  user: { id: "1", email: "a@b.c", username: "Ania", role: "admin" },
});

const answer = (config: InternalAxiosRequestConfig, status: number) => {
  const response = { status, data: {}, statusText: "", headers: {}, config };
  if (status < 400) return response;
  throw new AxiosError("refused", "", config, null, response);
};

beforeEach(() => {
  setSession(session("old"));
  api.defaults.adapter = async (config) =>
    answer(config, config.headers.Authorization === "Bearer new" ? 200 : 401);
});
afterEach(() => vi.restoreAllMocks());

it("refreshes once for the requests that fail together", async () => {
  const post = vi
    .spyOn(axios, "post")
    .mockResolvedValue({ data: session("new") });
  const responses = await Promise.all([api.get("/a"), api.get("/b")]);
  expect(responses.map((response) => response.status)).toEqual([200, 200]);
  expect(post).toHaveBeenCalledTimes(1);
  expect(getSession()?.accessToken).toBe("new");
});

it("logs out when the refresh is refused", async () => {
  vi.spyOn(axios, "post").mockRejectedValue(
    new AxiosError("no", "", undefined, null, { status: 401 } as never),
  );
  await expect(api.get("/a")).rejects.toThrow();
  expect(getSession()).toBeNull();
});

it("stays logged in when the network is down", async () => {
  vi.spyOn(axios, "post").mockRejectedValue(new AxiosError("Network Error"));
  await expect(api.get("/a")).rejects.toThrow();
  expect(getSession()).not.toBeNull();
});
