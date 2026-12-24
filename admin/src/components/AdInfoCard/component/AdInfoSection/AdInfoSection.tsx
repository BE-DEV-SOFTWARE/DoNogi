import { AdInfoRow } from "@/components/AdInfoRow/AdInfoRow";
import { Tag } from "@/components/Tag/Tag";
import { AdType } from "@/helpers/enums";
import styles from "./AdInfoSection.module.scss";

interface AdInfoSectionProps {
  id: string;
  userPosted?: {
    id: string;
    email: string;
    username: string;
  };
  validatedBy?: string;
  adType: AdType;
}

export const AdInfoSection = ({
  id,
  userPosted,
  validatedBy,
  adType,
}: AdInfoSectionProps) => {
  return (
    <>
      <AdInfoRow label="Ad id:">
        <p>{id}</p>
      </AdInfoRow>
      <AdInfoRow label="Posted by:">
        <p className={styles.textGradient}>{userPosted?.email || "MISSING"}</p>
      </AdInfoRow>
      {validatedBy ? (
        <AdInfoRow label="Validated by:">
          <p>{validatedBy}</p>
        </AdInfoRow>
      ) : null}
      <AdInfoRow label="Looking for:">
        {adType === AdType.LostMyPet ? <Tag text="pet" /> : null}
        {adType === AdType.FoundAPet ? <Tag text="owner" /> : null}
      </AdInfoRow>
    </>
  );
};
