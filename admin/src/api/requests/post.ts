import { api } from "../axios";
import { AdDTO } from "./types/get.types";
import { CreateAdDTO, JWTokenDTO } from "./types/post.types";

type LoginData = {
  email: string;
  password: string;
};

export const postUserLogin = async (reqData: LoginData) =>
  (
    await api.post<JWTokenDTO>("/auth/email/login", {
      ...reqData,
      deviceId: "losowy string",
    })
  ).data;

export const postRefreshToken = async (
  refreshToken?: string,
  authToken?: string,
) =>
  (
    await api.post<{
      token: string;
      refreshToken: string;
      tokenExpires: string;
    }>(
      "/auth/refresh",
      { refreshToken }, // request body. Refresh token as refreshToken
      {
        headers: { Authorization: `Bearer ${authToken}` },
      },
    )
  ).data;

export const postNewAd = async (adDto: CreateAdDTO, header: string) =>
  (
    await api.post<AdDTO>(
      "/advertisements",
      { ...adDto },
      {
        headers: { Authorization: header },
      },
    )
  ).data;

export const postAdImg = async (id: string, pics: File[], header: string) => {
  const formData = new FormData();
  pics.forEach((v) => formData.append("file", v));
  return (
    await api.post(`advertisements/${id}/picture`, formData, {
      headers: { Authorization: header },
    })
  ).data;
};
