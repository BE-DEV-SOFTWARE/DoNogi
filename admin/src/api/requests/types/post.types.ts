export interface JWTokenDTO {
  token: string;
  refreshToken: string;
  tokenExpiresAt: string;
}

export interface CreateAdDTO {
  gender: string;
  breed: string;
  petType: string;
  colors: string[];
  petSize: string;
  coordinates: {
    lat: number;
    lng: number;
  };
  adType: string;
  date: string;
  description: string;
  address: string;
}
