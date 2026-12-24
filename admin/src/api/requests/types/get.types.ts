import { AdType, PetColor, PetGender, PetSize, PetType } from "@/helpers/enums";

export interface UsersListDTO {
  hasNextPage: boolean;
  data: UserData[];
}

export interface UserData {
  id: string;
  email: string;
  username: string;
  provider: string;
  banned: boolean;
  isUserRegistered: boolean;
  language: string;
  status_info: string;
  createdDate: string;
  updatedDate: string;
  lastLoginDate: string;
  deletedDate: string;
  deviceId: string;
  osVersion: string;
}

type Coordinates = {
  lat: number;
  lng: number;
};

export interface AdDTO {
  id: string;
  gender: PetGender;
  breed: string;
  petType: PetType;
  pictures: string[];
  colors: PetColor[];
  petSize: PetSize;
  coordinates: Coordinates;
  adType: AdType;
  date: string;
  creationDate: string;
  isVerified: boolean;
  isResearch: boolean;
  updatedDate: string;
  description: string;
  address: string;
  externalAdLink: string;
  deletedDate: string;
  author?: {
    id: string;
    email: string;
    username: string;
  };
  validatedBy?: string;
}

export interface AllAdsPaginatedDTO {
  hasNextPage: boolean;
  data: AdDTO[];
}

export interface GeocodeResultDTO {
  address_component: {
    long_name: string;
    short_name: string;
    types: string[];
  }[];
  formatted_address: string;
  geometry: {
    location: {
      lat: string;
      lng: string;
    };
  };
}

export interface GeocodeResponseDTO {
  results: GeocodeResultDTO[];
  status: string;
}
