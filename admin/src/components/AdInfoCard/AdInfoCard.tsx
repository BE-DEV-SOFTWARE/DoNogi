import { AdDTO } from "@/api/requests/types/get.types";
import {
  Card,
  CardContent,
  CardHeader,
  CardTitle,
} from "@/components/Card/Card";
import { PropsWithChildren } from "react";
import { AdInfoSection } from "./component/AdInfoSection/AdInfoSection";
import { AdminInfoSection } from "./component/AdminInfoSection/AdminInfoSection";
import { ImageSection } from "./component/ImageSection/ImageSection";
import { PetInfoSection } from "./component/PetInfoSection/PetInfoSection";

type AdInfoCardProps = PropsWithChildren & AdDTO;

export const AdInfoCard = ({
  id,
  gender,
  breed,
  petType,
  pictures,
  colors,
  petSize,
  coordinates,
  adType,
  date,
  description,
  address,
  externalAdLink,
  author,
  validatedBy,
  children,
}: AdInfoCardProps) => {
  return (
    <Card className="rounded-t-xl border-white border border-solid shadow-lg max-w-[95.375rem]">
      <CardHeader className=" rounded-t-xl bg-[--main-orange] mb-6">
        <CardTitle className="text-2xl text-[--brown-dark]">#{id}</CardTitle>
      </CardHeader>
      <CardContent className="grid grid-cols-[1fr_1fr] gap-8">
        <div>
          <AdInfoSection
            id={id}
            userPosted={author}
            validatedBy={validatedBy}
            adType={adType}
          />
          <ImageSection pictures={pictures} />
          <AdminInfoSection externalAdLink={externalAdLink} />
        </div>
        <PetInfoSection
          gender={gender}
          breed={breed}
          petType={petType}
          colors={colors}
          petSize={petSize}
          coordinates={coordinates}
          description={description}
          address={address}
          date={date}
        />
        <div className="w-full flex justify-end col-start-2">{children}</div>
      </CardContent>
    </Card>
  );
};
