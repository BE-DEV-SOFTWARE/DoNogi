import { CopyText } from "@/components/CopyText/CopyText";
import { AdInfoRow } from "@/components/AdInfoRow/AdInfoRow";
import { Tag } from "@/components/Tag/Tag";
import { AdType } from "@/helpers/enums";
import styles from "./AdInfoSection.module.css";

interface AdInfoSectionProps {
  userPosted?: {
    id: string;
    email: string;
    username: string;
  };
  adType: AdType;
}

export const AdInfoSection = ({ userPosted, adType }: AdInfoSectionProps) => {
  return (
    <>
      <AdInfoRow label="Posted by:">
        {userPosted?.email ? (
          <CopyText
            text={userPosted.email}
            title="Copy email"
            textClassName={styles.textGradient}
          />
        ) : (
          <p className={styles.textGradient}>MISSING</p>
        )}
      </AdInfoRow>
      <AdInfoRow label="Looking for:">
        {adType === AdType.LostMyPet ? <Tag text="pet" /> : null}
        {adType === AdType.FoundAPet ? <Tag text="owner" /> : null}
      </AdInfoRow>
    </>
  );
};
