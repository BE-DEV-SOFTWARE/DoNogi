import { CopyText } from "@/components/CopyText/CopyText";
import { AdDTO } from "@/api/types";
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
  children,
}: AdInfoCardProps) => {
  return (
    <Card className="w-full min-w-0 rounded-t-xl border border-solid border-white bg-white shadow-lg">
      <CardHeader className="mb-2 rounded-t-xl bg-(--main-orange) px-4 py-3 pr-12">
        <CardTitle className="flex items-center text-xs leading-5 md:text-sm text-(--brown-dark)">
          #
          <CopyText text={id} title="Copy id" />
        </CardTitle>
      </CardHeader>
      <CardContent className="grid grid-cols-1 gap-x-6 gap-y-2 px-4 pb-4 md:grid-cols-2">
        <div>
          <AdInfoSection userPosted={author} adType={adType} />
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
        <div className="mt-2 flex w-full justify-end md:col-span-2">
          {children}
        </div>
      </CardContent>
    </Card>
  );
};
