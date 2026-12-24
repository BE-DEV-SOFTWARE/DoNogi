import { useAds } from "@/api/hooks";
import { Card } from "@/components/Card/Card";
import { CreateAdModal } from "@/components/Modal/CreateAdModal/CreateAdModal";
import { PageHeader } from "@/components/PageHeader/PageHeader";
import { TableLoader } from "@/components/TableLoader/TableLoader";
import InfiniteScroll from "react-infinite-scroll-component";
import { AdsTable } from "./components/AdsTable/AdsTable";

export const AdsUserTable = () => {
  const { data, isFetching, fetchNextPage, hasNextPage } = useAds();

  return (
    <>
      <div className="flex w-full items-center justify-between gap-3">
        <PageHeader>Ads</PageHeader>
        <CreateAdModal />
      </div>
      <Card className="flex flex-col w-full justify-center mt-4 overflow-hidden bg-white p-0.5">
        <InfiniteScroll
          dataLength={data?.length ?? 0}
          next={fetchNextPage}
          hasMore={hasNextPage}
          loader={null}
          className="p-0 m-0 w-full"
        >
          <AdsTable isLoading={isFetching} adsData={data} />
          {isFetching ? <TableLoader /> : null}
        </InfiniteScroll>
      </Card>
    </>
  );
};
