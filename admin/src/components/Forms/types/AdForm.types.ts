import { PetColor } from "@/helpers/enums";

export type AdFormValues = {
  gender: string;
  breed: string;
  petType: string;
  colors: PetColor[];
  petSize: string;
  lat: number;
  lng: number;
  adType: string;
  date: string;
  description: string;
  address: string;
  externalAdLink: string;
  file: File[];
};
