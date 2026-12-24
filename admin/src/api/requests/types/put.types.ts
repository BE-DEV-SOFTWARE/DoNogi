export interface UpdateAdDTO {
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
  externalAdLink: string;
}
