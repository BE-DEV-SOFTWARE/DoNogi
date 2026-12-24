import { AdInfoRow } from "@/components/AdInfoRow/AdInfoRow";

interface AdminInfoSectionProps {
  externalAdLink: string | null;
}

export const AdminInfoSection = ({ externalAdLink }: AdminInfoSectionProps) => {
  return (
    <>
      {externalAdLink ? (
        <AdInfoRow label="External links:">
          <p className="overflow-hidden text-ellipsis whitespace-nowrap max-w-sm">
            {externalAdLink}
          </p>
        </AdInfoRow>
      ) : null}
    </>
  );
};
