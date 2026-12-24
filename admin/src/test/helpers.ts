import {
  AdType,
  PetBreed,
  PetColor,
  PetGender,
  PetSize,
  PetType,
} from "@/helpers/enums";

export const mockAdObject = {
  id: "15b8c253-6a0d-41d6-bcff-bf893511e681",
  gender: PetGender.Male,
  breed: PetBreed.DogGermanShepherd,
  petType: PetType.Dog,
  pictures: ["test-url"],
  colors: [PetColor.Brown],
  petSize: PetSize.Small,
  coordinates: {
    lat: 21.77622,
    lng: -4.22451,
  },
  adType: AdType.LostMyPet,
  status: "lost",
  date: "2023-12-08T10:15:48.866Z",
  createdAt: "2023-12-08T10:15:48.866Z",
  isVerified: true,
  updatedAt: "2023-12-08T10:15:48.866Z",
  description:
    "Neque porro quisquam est qui dolorem ipsum quia dolor sit amet, consectetur, adipisci velit... test",
  address: "address",
  externalAdLink: "link",
  archivedAt: null,
};
