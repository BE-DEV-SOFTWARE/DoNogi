import { Session } from "@/auth/session";
import { api, geocodeApi } from "./axios";
import {
  AdDTO,
  AdInput,
  GeocodeResponse,
  Page,
  UserData,
  UserUpdate,
} from "./types";

const PAGE_SIZE = 20;

export const requestCode = (email: string) =>
  api.post("/auth/otp/request", { email });

export const verifyCode = async (email: string, code: string) =>
  (await api.post<Session>("/auth/otp/verify", { email, code })).data;

export const getUsers = async (page: number) =>
  (
    await api.get<Page<UserData>>("/users", {
      params: { page, limit: PAGE_SIZE },
    })
  ).data;

export const putUser = async (id: string, user: UserUpdate) =>
  (await api.put<UserData>(`/users/${id}`, user)).data;

export const archiveUser = (id: string) => api.delete(`/users/${id}/archive`);

export const getAds = async (page: number) =>
  (
    await api.get<Page<AdDTO>>("/advertisements", {
      params: {
        page,
        limit: PAGE_SIZE,
        withUnverified: true,
        withFoundPets: true,
      },
    })
  ).data;

export const getUnverifiedAds = async () =>
  (await api.get<AdDTO[]>("/advertisements/unverified")).data;

export const postAd = async (ad: AdInput) =>
  (await api.post<AdDTO>("/advertisements", ad)).data;

export const putAd = async (id: string, ad: AdInput) =>
  (await api.put<AdDTO>(`/advertisements/${id}`, ad)).data;

export const verifyAd = (id: string) => api.put(`/advertisements/${id}/verify`);

export const archiveAd = (id: string) =>
  api.delete(`/advertisements/${id}/archive`);

export const postAdPictures = (id: string, files: File[]) => {
  const form = new FormData();
  files.forEach((file) => form.append("file", file));
  return api.post(`/advertisements/${id}/picture`, form);
};

export const deleteAdPicture = (id: string, url: string) =>
  api.delete(`/advertisements/${id}/picture`, { data: { url } });

export const getCoordinates = async (address: string) => {
  const { data } = await geocodeApi.get<GeocodeResponse>("/json", {
    params: { address, key: import.meta.env.VITE_GOOGLE_API_KEY },
  });
  return data.results[0]?.geometry.location ?? null;
};
