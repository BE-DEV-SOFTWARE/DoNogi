import { UserData } from "@/api/requests/types/get.types";
import { Table, TableBody } from "@/components/Table/Table";
import { NoRecords } from "./NoRecords/NoRecords";
import { UsersTableHeader } from "./UsersTableHeader/UsersTableHeader";
import { UsersTableRow } from "./UsersTableRow/UsersTableRow";

interface UsersTableProps {
  onDeleteClick: (adId: string) => Promise<void>;
  isDeleting: boolean;
  isUserListLoading: boolean;
  userData?: UserData[];
}

export const UsersTable = ({
  onDeleteClick,
  isDeleting,
  userData,
  isUserListLoading,
}: UsersTableProps) => {
  return (
    <Table>
      <UsersTableHeader />
      <TableBody>
        {userData?.length ? (
          userData.map(({ username, email, id }, idx) => (
            <UsersTableRow
              username={username}
              email={email}
              id={id}
              isDeleting={isDeleting}
              key={id + idx}
              onDeleteClick={onDeleteClick}
            />
          ))
        ) : (
          <NoRecords isListLoading={isUserListLoading} />
        )}
      </TableBody>
    </Table>
  );
};
