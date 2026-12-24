import { ADS_TYPE, useAds } from "@/api/apiHooks/useAds";
import { Card } from "@/components/Card/Card";
import { CreateAdModal } from "@/components/Modal/CreateAdModal/CreateAdModal";
import { PageHeader } from "@/components/PageHeader/PageHeader";
import { TableLoader } from "@/components/TableLoader/TableLoader";
import InfiniteScroll from "react-infinite-scroll-component";
import { AdsTable } from "./components/AdsTable/AdsTable";

export const AdsUserTable = () => {
  const { data, isLoading, fetchNextPage, isFetching, hasNextPage } = useAds(
    ADS_TYPE.ALL,
  );
  console.log(data);
  const isDataLoading = isLoading || isFetching;

  return (
    <>
      <div className="self-start flex justify-between items-center w-full">
        <PageHeader>Ads</PageHeader>
        <CreateAdModal />
      </div>
      <Card className="flex flex-col w-full  justify-center p-0.5 mt-8 bg-white">
        <InfiniteScroll
          dataLength={data ? data.length : 0}
          next={() => fetchNextPage()}
          hasMore={hasNextPage}
          loader={null}
          className="p-0 m-0 w-full"
        >
          <AdsTable isLoading={isLoading || isFetching} adsData={data} />
          {isDataLoading ? <TableLoader /> : null}
        </InfiniteScroll>
      </Card>
    </>
  );
};
