import { getSession, Session, setSession } from "@/auth/session";
import axios, { AxiosError, InternalAxiosRequestConfig } from "axios";
import { toast } from "react-toastify";

export const api = axios.create({
  baseURL: import.meta.env.VITE_BASE_API_URL,
  // colors=brown&colors=white
  paramsSerializer: { indexes: null },
});

export const geocodeApi = axios.create({
  baseURL: import.meta.env.VITE_GEOCODE_API_URL,
});

type RetriableRequest = InternalAxiosRequestConfig & { retried?: boolean };

api.interceptors.request.use((config) => {
  const session = getSession();
  if (session) {
    config.headers.Authorization = `Bearer ${session.accessToken}`;
  }
  return config;
});

let refreshing: Promise<void> | null = null;

const refresh = async (refreshToken: string) => {
  // Not with `api`, so a refused refresh is not refreshed again
  const { data } = await axios.post<Session>(
    `${import.meta.env.VITE_BASE_API_URL}/auth/refresh`,
    { refreshToken },
  );
  setSession(data);
};

const errorMessage = (error: AxiosError<{ detail?: unknown }>) => {
  const detail = error.response?.data?.detail;
  return typeof detail === "string" ? detail : error.message;
};

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError<{ detail?: unknown }>) => {
    const request = error.config as RetriableRequest | undefined;
    const session = getSession();

    if (
      error.response?.status === 401 &&
      session &&
      request &&
      !request.retried
    ) {
      request.retried = true;
      // Requests that fail together share the same refresh
      refreshing ??= refresh(session.refreshToken).finally(() => {
        refreshing = null;
      });
      try {
        await refreshing;
      } catch (refreshError) {
        // Without an answer the session can still be good: keep it
        if (axios.isAxiosError(refreshError) && refreshError.response) {
          setSession(null);
        }
        throw error;
      }
      return api(request);
    }

    toast.error(errorMessage(error));
    throw error;
  },
);
