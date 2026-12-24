import { UserData, UserUpdate } from "@/api/types";
import { Table, TableBody } from "@/components/Table/Table";
import { NoRecords } from "./NoRecords/NoRecords";
import { UsersTableHeader } from "./UsersTableHeader/UsersTableHeader";
import { UsersTableRow } from "./UsersTableRow/UsersTableRow";

interface UsersTableProps {
  users?: UserData[];
  currentUserId: string;
  isLoading: boolean;
  isSaving: boolean;
  onUpdate: (id: string, user: UserUpdate) => void;
  onDelete: (id: string) => void;
}

export const UsersTable = ({
  users,
  currentUserId,
  isLoading,
  isSaving,
  onUpdate,
  onDelete,
}: UsersTableProps) => {
  return (
    <Table>
      <UsersTableHeader />
      <TableBody>
        {users?.length ? (
          users.map((user) => (
            <UsersTableRow
              key={user.id}
              user={user}
              // Administrators cannot lock themselves out
              disabled={isSaving || user.id === currentUserId}
              onUpdate={(values) => onUpdate(user.id, values)}
              onDelete={() => onDelete(user.id)}
            />
          ))
        ) : (
          <NoRecords isListLoading={isLoading} />
        )}
      </TableBody>
    </Table>
  );
};
