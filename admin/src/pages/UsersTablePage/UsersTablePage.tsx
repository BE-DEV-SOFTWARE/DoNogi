import { useDeleteUser } from "@/api/apiHooks/useDeleteUser";
import { useUsersList } from "@/api/apiHooks/useUsersList";
import { Card } from "@/components/Card/Card";
import { PageHeader } from "@/components/PageHeader/PageHeader";
import { TableLoader } from "@/components/TableLoader/TableLoader";
import InfiniteScroll from "react-infinite-scroll-component";
import "./UsersTablePage.scss";
import { UsersTable } from "./components/UsersTable/UsersTable";

export const UsersTablePage = () => {
  const {
    data,
    isLoading: isUserListLoading,
    fetchNextPage,
    hasNextPage,
  } = useUsersList();

  const { mutateAsync, isPending: isUserDeleteLoading } = useDeleteUser();

  const handleUserDelete = async (id: string) => {
    if (window.confirm("Are you sure?")) await mutateAsync(id);
  };

  return (
    <>
      <div className="self-start flex justify-start items-center w-full">
        <PageHeader>Users</PageHeader>
        {/* <SearchInput /> */}
      </div>
      <Card className="flex flex-col w-full justify-center p-0.5 mt-8 bg-white">
        <InfiniteScroll
          dataLength={data ? data.length : 0}
          next={() => fetchNextPage()}
          hasMore={hasNextPage}
          loader={null}
          className="p-0 m-0 w-full"
        >
          <UsersTable
            onDeleteClick={handleUserDelete}
            isDeleting={isUserDeleteLoading}
            userData={data}
            isUserListLoading={isUserListLoading}
          />
          {isUserListLoading ? <TableLoader /> : null}
        </InfiniteScroll>
      </Card>
    </>
  );
};
