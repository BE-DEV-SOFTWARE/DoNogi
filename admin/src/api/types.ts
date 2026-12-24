import { AdType, PetColor, PetGender, PetSize, PetType } from "@/helpers/enums";
import { Coordinates } from "@/helpers/types";

export type Page<T> = {
  data: T[];
  hasNextPage: boolean;
};

export type UserData = {
  id: string;
  email: string;
  username: string;
  role: "admin" | "moderator" | "user";
  banned: boolean;
  language: string;
  createdAt: string;
  lastLoginAt: string | null;
  archivedAt: string | null;
};

export type UserUpdate = Partial<Pick<UserData, "role" | "banned">>;

export type AdDTO = {
  id: string;
  gender: PetGender;
  breed: string;
  petType: PetType;
  pictures: string[];
  colors: PetColor[];
  petSize: PetSize;
  coordinates: Coordinates;
  adType: AdType;
  status: string;
  date: string;
  isVerified: boolean;
  description: string;
  address: string;
  externalAdLink: string | null;
  createdAt: string;
  updatedAt: string | null;
  archivedAt: string | null;
  author?: {
    id: string;
    email: string;
    username: string;
  };
};

export type AdInput = {
  gender: string;
  breed: string;
  petType: string;
  colors: string[];
  petSize: string;
  coordinates: Coordinates;
  adType: string;
  date: string;
  description: string;
  address: string;
  externalAdLink: string;
};

export type GeocodeResponse = {
  results: { geometry: { location: Coordinates } }[];
  status: string;
};
