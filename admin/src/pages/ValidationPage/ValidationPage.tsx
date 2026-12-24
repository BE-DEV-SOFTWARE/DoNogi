import { useArchiveAd, useUnverifiedAds, useVerifyAd } from "@/api/hooks";
import { AdInfoCard } from "@/components/AdInfoCard/AdInfoCard";
import { LoaderWithOverlay } from "@/components/LoaderWithOverlay/LoaderWithOverlay";
import { CreateAdModal } from "@/components/Modal/CreateAdModal/CreateAdModal";
import { PageHeader } from "@/components/PageHeader/PageHeader";
import { ValidationBtnSet } from "./components/ValidationBtnSet/ValidationBtnSet";

export const ValidationPage = () => {
  const verifyAd = useVerifyAd();
  const archiveAd = useArchiveAd();
  const { data, isLoading } = useUnverifiedAds();

  return (
    <>
      <div className="mb-4 flex w-full items-center justify-between gap-3">
        <PageHeader>Validation</PageHeader>
        <CreateAdModal />
      </div>
      <div className="grid w-full grid-cols-1 items-start gap-4 2xl:grid-cols-2">
        {data?.map((item) => (
          <AdInfoCard key={item.id} {...item}>
            <ValidationBtnSet
              onAcceptClick={() => verifyAd.mutate(item.id)}
              onRefuseClick={() => archiveAd.mutate(item.id)}
              disabled={verifyAd.isPending || archiveAd.isPending}
              adData={item}
            />
          </AdInfoCard>
        ))}
        {data?.length === 0 ? (
          <p className="text-sm text-(--brown-dark)">
            No ads are waiting for validation.
          </p>
        ) : null}
        {isLoading ? <LoaderWithOverlay /> : null}
      </div>
    </>
  );
};
