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
      <div className="self-start flex justify-between items-center w-full mb-8">
        <PageHeader>Validation</PageHeader>
        <CreateAdModal />
      </div>
      <div className="p-0 m-0 w-full flex flex-col gap-8">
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
          <p className="text-xl text-(--brown-dark)">
            No ads are waiting for validation.
          </p>
        ) : null}
        {isLoading ? <LoaderWithOverlay /> : null}
      </div>
    </>
  );
};
