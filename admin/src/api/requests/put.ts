import { api } from "../axios";
import { AdDTO } from "./types/get.types";
import { UpdateAdDTO } from "./types/put.types";

export const putVerifyAd = async (adId: string, authHeader: string) =>
  (
    await api.put(
      `/advertisements/${adId}/verify`,
      {},
      {
        headers: { Authorization: authHeader },
      },
    )
  ).data;

export const putUpdateAd = async (
  adId: string,
  adDto: UpdateAdDTO,
  header: string,
) =>
  (
    await api.put<AdDTO>(
      `/advertisements/${adId}`,
      { ...adDto },
      {
        headers: { Authorization: header },
      },
    )
  ).data;
