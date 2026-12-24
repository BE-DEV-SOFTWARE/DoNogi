import { api } from "../axios";
import { UserDTO } from "./types/delete.types";

export const deleteUser = async (userId: string, authHeader: string) =>
  (
    await api.delete<UserDTO>(`/users/${userId}/archive`, {
      headers: { Authorization: authHeader },
    })
  ).data;

export const deleteAd = async (adId: string, authHeader: string) =>
  (
    await api.delete(`/advertisements/${adId}/archive`, {
      headers: { Authorization: authHeader },
    })
  ).data;

export const deleteAdPicture = async (pictureId: string, authHeader: string) =>
  (
    await api.delete("/advertisements/picture", {
      data: { url: pictureId },
      headers: { Authorization: authHeader },
    })
  ).data;
