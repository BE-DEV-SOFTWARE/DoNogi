import { UserData, UserUpdate } from "@/api/types";
import { Button } from "@/components/Button/Button";
import { CopyButton } from "@/components/CopyButton/CopyButton";
import { TableCell, TableRow } from "@/components/Table/Table";

interface UsersTableRowProps {
  user: UserData;
  disabled: boolean;
  onUpdate: (user: UserUpdate) => void;
  onDelete: () => void;
}

const ROLES: UserData["role"][] = ["user", "moderator", "admin"];

export const UsersTableRow = ({
  user,
  disabled,
  onUpdate,
  onDelete,
}: UsersTableRowProps) => {
  return (
    <TableRow>
      <TableCell className="font-bold">
        {user.username}
        {user.banned ? <span className="text-red-600"> (banned)</span> : null}
      </TableCell>
      <TableCell>{user.email}</TableCell>
      <TableCell>
        <select
          aria-label={`Role of ${user.username}`}
          className="h-10 rounded-md border bg-white px-2"
          value={user.role}
          disabled={disabled}
          onChange={(event) =>
            onUpdate({ role: event.target.value as UserData["role"] })
          }
        >
          {ROLES.map((role) => (
            <option key={role}>{role}</option>
          ))}
        </select>
      </TableCell>
      <TableCell className="flex flex-row gap-3">
        <CopyButton label="Copy email" textToCopy={user.email} />
        <CopyButton label="Copy id" textToCopy={user.id} />
        <Button
          variant="outline"
          className="h-15 w-25"
          disabled={disabled}
          onClick={() => onUpdate({ banned: !user.banned })}
        >
          {user.banned ? "Unban" : "Ban"}
        </Button>
        <Button
          onClick={onDelete}
          className="bg-(--pastel-red) h-15 w-15 rounded-lg flex justify-center items-center hover:bg-(--pastel-red-accent)"
          disabled={disabled}
          variant="destructive"
        >
          <img src="/trash.svg" alt={`Delete ${user.username}`} />
        </Button>
      </TableCell>
    </TableRow>
  );
};
