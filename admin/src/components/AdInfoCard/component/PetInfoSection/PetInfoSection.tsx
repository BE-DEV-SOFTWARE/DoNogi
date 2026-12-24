import { AdInfoRow } from "@/components/AdInfoRow/AdInfoRow";
import { REGEXP_FIND_CAPITALIZED_LETTER } from "@/helpers/consts";
import { PetColor, PetGender, PetSize, PetType } from "@/helpers/enums";
import { formatDateTime } from "@/helpers/formatDateTime";
import { Coordinates } from "@/helpers/types";

interface PetInfoSectionProps {
  gender: PetGender;
  breed: string;
  petType: PetType;
  colors: PetColor[];
  petSize: PetSize;
  coordinates: Coordinates;
  date: string;
  description: string;
  address: string;
}

export const PetInfoSection = ({
  gender,
  breed,
  petType,
  colors,
  petSize,
  coordinates,
  date,
  description,
  address,
}: PetInfoSectionProps) => {
  return (
    <div>
      <AdInfoRow label="Type:">
        <p>{petType}</p>
      </AdInfoRow>

      <AdInfoRow label="Gender:">
        <p>{gender}</p>
      </AdInfoRow>
      <AdInfoRow label="Size:">
        <p>{petSize}</p>
      </AdInfoRow>

      <AdInfoRow label="Color:">
        <p className="capitalize">{colors.map((item) => `${item} `)}</p>
      </AdInfoRow>

      <AdInfoRow label="Breed:">
        <p className="capitalize">
          {breed
            ?.match(REGEXP_FIND_CAPITALIZED_LETTER)
            ?.slice(0, -1)
            .join(" ") || "NO DATA"}
        </p>
      </AdInfoRow>

      <AdInfoRow label="Date found:">
        <p>{formatDateTime(date)}</p>
      </AdInfoRow>

      <AdInfoRow label="Location:">
        <p>
          {coordinates.lat} - {coordinates.lng}
        </p>
        <p>{address}</p>
      </AdInfoRow>

      <AdInfoRow label="Description:">
        <p>{description}</p>
      </AdInfoRow>
    </div>
  );
};
