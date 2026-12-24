import { api, geocodeApi } from "../axios";
import {
  AdDTO,
  AllAdsPaginatedDTO,
  GeocodeResponseDTO,
  UsersListDTO,
} from "./types/get.types";

export const getUsersList = async (page: number, authHeader: string) =>
  (
    await api.get<UsersListDTO>("/users", {
      params: {
        page,
        limit: 20,
        archived: false,
      },
      headers: { Authorization: authHeader },
    })
  ).data;

export const getAllAds = async (page: number, header: string) =>
  (
    await api.get<AllAdsPaginatedDTO>("/advertisements", {
      params: {
        page,
        limit: 20,
        archived: false,
        //TODO: put back to true when withUnverified is corrected in the backend
        withUnverified: false,
        withFoundPets: true,
      },
      headers: { Authorization: header },
    })
  ).data;

export const getVerifiedAds = async (page: number, header: string) =>
  (
    await api.get<AllAdsPaginatedDTO>("/advertisements", {
      params: {
        page,
        limit: 20,
        archived: false,
        withUnverified: false,
        withFoundPets: false,
      },
      headers: { Authorization: header },
    })
  ).data;

export const getVerifiedAdsWithFoundPets = async (
  page: number,
  header: string,
) =>
  (
    await api.get<AllAdsPaginatedDTO>("/advertisements", {
      params: {
        page,
        limit: 20,
        archived: false,
        withUnverified: false,
        withFoundPets: true,
      },
      headers: { Authorization: header },
    })
  ).data;

export const getUnverifiedAllAdsWithoutPets = async (
  page: number,
  header: string,
) =>
  (
    await api.get<AllAdsPaginatedDTO>("/advertisements", {
      params: {
        page,
        limit: 20,
        archived: false,
        withUnverified: true,
        withFoundPets: false,
      },
      headers: { Authorization: header },
    })
  ).data;

export const getAddressGeocode = async (address: string) =>
  (
    await geocodeApi.get<GeocodeResponseDTO>("/json", {
      params: {
        address: address,
        key: import.meta.env.VITE_GOOGLE_API_KEY,
      },
    })
  ).data;

export const getUnverifiedAds = async (header: string) =>
  (
    await api.get<AdDTO[]>("/advertisements/unverified", {
      headers: { Authorization: header },
    })
  ).data;
