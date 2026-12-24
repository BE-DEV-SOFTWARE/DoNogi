import { useDeleteAd } from "@/api/apiHooks/useDeleteAd";
import { useVerifyAd } from "@/api/apiHooks/useVerifyAd";
import { AdInfoCard } from "@/components/AdInfoCard/AdInfoCard";
import { LoaderWithOverlay } from "@/components/LoaderWithOverlay/LoaderWithOverlay";
import { CreateAdModal } from "@/components/Modal/CreateAdModal/CreateAdModal";
import { PageHeader } from "@/components/PageHeader/PageHeader";
import { ValidationBtnSet } from "./components/ValidationBtnSet/ValidationBtnSet";
import { useUnverifiedAds } from "@/api/apiHooks/useUnverifiedAds";

export const ValidationPage = () => {
  const { mutateAsync: mutateVerifyAd, isPending: isAdVerifyPending } =
    useVerifyAd();

  const { mutateAsync: mutateDeleteAd, isPending: isAdDeletePending } =
    useDeleteAd();

  const { data, isLoading } = useUnverifiedAds();

  const isMutationPending = isAdVerifyPending || isAdDeletePending;

  return (
    <>
      <div className="self-start flex justify-between items-center w-full mb-8">
        <PageHeader>Validation</PageHeader>
        <CreateAdModal />
      </div>
      <div className="p-0 m-0 w-full h-full min-h-[80vh] flex flex-col justify-center gap-8">
        {data?.map((item) => (
          <AdInfoCard key={item.id} {...item}>
            <ValidationBtnSet
              onAcceptClick={() => mutateVerifyAd(item.id)}
              onRefuseClick={() => mutateDeleteAd(item.id)}
              disabled={isMutationPending}
              adData={item}
            />
          </AdInfoCard>
        ))}
        {isLoading ? <LoaderWithOverlay /> : null}
      </div>
    </>
  );
};
