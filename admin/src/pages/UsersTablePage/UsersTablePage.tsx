import { useArchiveUser, useUpdateUser, useUsers } from "@/api/hooks";
import { useSession } from "@/auth/useSession";
import { Card } from "@/components/Card/Card";
import { PageHeader } from "@/components/PageHeader/PageHeader";
import { TableLoader } from "@/components/TableLoader/TableLoader";
import InfiniteScroll from "react-infinite-scroll-component";
import { Navigate } from "react-router-dom";
import { UsersTable } from "./components/UsersTable/UsersTable";
import "./UsersTablePage.css";

const Users = ({ currentUserId }: { currentUserId: string }) => {
  const { data, isFetching, fetchNextPage, hasNextPage } = useUsers();
  const archiveUser = useArchiveUser();
  const updateUser = useUpdateUser();

  return (
    <>
      <PageHeader>Users</PageHeader>
      <Card className="flex flex-col w-full justify-center mt-4 overflow-hidden bg-white p-0.5">
        <InfiniteScroll
          dataLength={data?.length ?? 0}
          next={fetchNextPage}
          hasMore={hasNextPage}
          loader={null}
          className="p-0 m-0 w-full"
        >
          <UsersTable
            users={data}
            currentUserId={currentUserId}
            isLoading={isFetching}
            isSaving={archiveUser.isPending || updateUser.isPending}
            onUpdate={(id, user) => updateUser.mutate({ id, ...user })}
            onDelete={(id) => {
              if (window.confirm("Are you sure?")) archiveUser.mutate(id);
            }}
          />
          {isFetching ? <TableLoader /> : null}
        </InfiniteScroll>
      </Card>
    </>
  );
};

export const UsersTablePage = () => {
  const session = useSession();

  // The API only shows the users to administrators
  return session?.user.role === "admin" ? (
    <Users currentUserId={session.user.id} />
  ) : (
    <Navigate to="/validation" replace />
  );
};
